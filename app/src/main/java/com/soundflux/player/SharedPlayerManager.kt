package com.soundflux.player

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.soundflux.R
import com.soundflux.analytics.AnalyticsManager
import com.soundflux.data.model.MediaTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlaybackState(
    val songId: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val genre: String = "",
    val durationMs: Int = 0,
    val positionMs: Int = 0,
    val isPlaying: Boolean = false,
    val isLoaded: Boolean = false,
    val artworkResId: Int = R.drawable.ic_launcher_foreground
) {
    val progress: Float
        get() = if (durationMs == 0) 0f else (positionMs / durationMs.toFloat()).coerceIn(0f, 1f)

    val durationText: String
        get() = formatMillisStatic(durationMs)

    val currentTimeText: String
        get() = formatMillisStatic(positionMs)

    companion object {
        fun formatMillisStatic(value: Int): String {
            if (value <= 0) return "0:00"
            val totalSeconds = value / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return "%d:%02d".format(minutes, seconds)
        }
    }
}

object SharedPlayerManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var exoPlayer: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private var progressJob: Job? = null
    private var queue: List<MediaTrack> = emptyList()
    private var currentIndex: Int = -1
    private var appContext: Context? = null
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun ensureDefaultTrack(context: Context) {
        if (_state.value.isLoaded) return
        val defaultTrack = MediaTrack(
            id = "song_nwa",
            title = "Straight Outta Compton",
            artist = "N.W.A",
            album = "Straight Outta Compton",
            genre = "Hip-Hop",
            durationMs = 0,
            audioUrl = "android.resource://${context.packageName}/raw/nwa_straight_outta_compton",
            artworkResId = R.drawable.ic_launcher_foreground
        )
        queue = listOf(defaultTrack)
        currentIndex = 0
        appContext = context.applicationContext
        initializePlayer(appContext!!)
        updatePlaylist(autoPlay = false)
    }

    fun playTrack(
        context: Context,
        track: MediaTrack,
        trackQueue: List<MediaTrack>,
        forcePlay: Boolean = true
    ) {
        val appCtx = context.applicationContext
        appContext = appCtx
        initializePlayer(appCtx)
        queue = if (trackQueue.isNotEmpty()) trackQueue else listOf(track)
        currentIndex = queue.indexOfFirst { it.id == track.id }.takeIf { it >= 0 } ?: 0
        if (!forcePlay && _state.value.songId == track.id && exoPlayer != null) {
            return
        }
        updatePlaylist(autoPlay = true)
    }

    fun playNext(context: Context? = appContext) {
        val player = exoPlayer ?: return
        context?.applicationContext?.let { appContext = it }
        if (queue.isEmpty()) {
            restart()
            return
        }
        player.seekToNextMediaItem()
        player.playWhenReady = true
    }

    fun playPrevious(context: Context? = appContext) {
        val player = exoPlayer ?: return
        context?.applicationContext?.let { appContext = it }
        if (queue.isEmpty()) {
            restart()
            return
        }
        player.seekToPreviousMediaItem()
        player.playWhenReady = true
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            maybeTrackAnalytics()
            player.play()
        }
        updateStateFromPlayer(player)
        if (player.isPlaying) startProgressUpdates() else stopProgressUpdates()
    }

    fun pause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            stopProgressUpdates()
            updateStateFromPlayer(player)
        }
    }

    fun seekToFraction(fraction: Float) {
        val player = exoPlayer ?: return
        val clamped = fraction.coerceIn(0f, 1f)
        val duration = player.duration.takeIf { it != C.TIME_UNSET } ?: return
        val target = (duration * clamped).toLong()
        player.seekTo(target)
        updateStateFromPlayer(player)
    }

    fun restart() {
        val player = exoPlayer ?: return
        player.seekTo(0)
        player.playWhenReady = player.playWhenReady
        updateStateFromPlayer(player)
    }

    fun setVolume(volume: Float) {
        val player = exoPlayer ?: return
        val clamped = volume.coerceIn(0f, 1f)
        player.volume = clamped
    }

    fun release() {
        releasePlayer()
        queue = emptyList()
        currentIndex = -1
        appContext = null
        _state.value = PlaybackState()
    }

    private fun updatePlaylist(autoPlay: Boolean) {
        val player = exoPlayer ?: return
        if (queue.isEmpty()) return
        val items = queue.map { it.toMediaItem() }
        player.setMediaItems(items, currentIndex.coerceIn(0, items.lastIndex), C.TIME_UNSET)
        player.prepare()
        player.playWhenReady = autoPlay
        if (autoPlay) {
            maybeTrackAnalytics()
            startProgressUpdates()
        } else {
            stopProgressUpdates()
        }
        updateStateFromPlayer(player)
    }

    private fun releasePlayer() {
        stopProgressUpdates()
        mediaSession?.release()
        mediaSession = null
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun startProgressUpdates() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (true) {
                val player = exoPlayer ?: break
                if (!player.isPlaying) break
                _state.update {
                    it.copy(
                        positionMs = player.currentPosition.toInt().coerceAtLeast(0),
                        isPlaying = true
                    )
                }
                delay(200)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun initializePlayer(context: Context) {
        if (exoPlayer != null) return
        val appCtx = context.applicationContext
        exoPlayer = ExoPlayer.Builder(appCtx)
            .setHandleAudioBecomingNoisy(true)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .build()
            .also { player ->
                player.addListener(object : Player.Listener {
                    override fun onEvents(player: Player, events: Player.Events) {
                        if (
                            events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION) ||
                            events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED) ||
                            events.contains(Player.EVENT_POSITION_DISCONTINUITY) ||
                            events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED)
                        ) {
                            updateStateFromPlayer(player)
                            if (player.isPlaying) {
                                startProgressUpdates()
                            } else {
                                stopProgressUpdates()
                            }
                        }
                    }
                })
            }
        mediaSession = MediaSession.Builder(appCtx, exoPlayer!!).build()
    }

    private fun updateStateFromPlayer(player: Player) {
        currentIndex = player.currentMediaItemIndex.takeIf { it >= 0 } ?: currentIndex
        val track = queue.getOrNull(currentIndex)
        val duration = player.duration
        val resolvedDuration = when {
            duration == C.TIME_UNSET -> track?.durationMs ?: 0
            duration > Int.MAX_VALUE -> Int.MAX_VALUE
            else -> duration.toInt()
        }
        _state.update {
            it.copy(
                songId = track?.id.orEmpty(),
                title = track?.title.orEmpty(),
                artist = track?.artist.orEmpty(),
                album = track?.album.orEmpty(),
                genre = track?.genre.orEmpty(),
                durationMs = resolvedDuration,
                positionMs = player.currentPosition.toInt().coerceAtLeast(0),
                isPlaying = player.isPlaying,
                isLoaded = track != null,
                artworkResId = track?.artworkResId ?: R.drawable.ic_launcher_foreground
            )
        }
    }

    private fun MediaTrack.toMediaItem(): MediaItem {
        val uri = audioUrl.takeIf { it.isNotBlank() }
            ?: "android.resource://${appContext?.packageName}/raw/nwa_straight_outta_compton"
        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setGenre(genre)
                    .build()
            )
            .build()
    }

    private fun maybeTrackAnalytics() {
        val track = queue.getOrNull(currentIndex) ?: return
        AnalyticsManager.trackPlaybackStart(
            trackId = track.id,
            trackTitle = track.title,
            artist = track.artist,
            genre = track.genre
        )
    }
}