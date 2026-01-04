package com.soundflux.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.soundflux.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerService : Service() {

    private val binder = PlayerBinder()
    private lateinit var exoPlayer: ExoPlayer
    private lateinit var audioManager: AudioManager
    private lateinit var focusRequest: AudioFocusRequest
    private val serviceScope = CoroutineScope(Dispatchers.Main)

    private val _state = MutableStateFlow(PlayerState())
    val state = _state.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            .setOnAudioFocusChangeListener { focus ->
                if (focus <= 0) pause()
            }
            .build()

        exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(
                Media3AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .build()
            .also { player ->
                player.addListener(object : Player.Listener {
                    override fun onEvents(player: Player, events: Player.Events) {
                        serviceScope.launch {
                            _state.value = _state.value.copy(
                                isPlaying = player.isPlaying,
                                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                                duration = player.duration.coerceAtLeast(0),
                                position = player.currentPosition.coerceAtLeast(0)
                            )
                        }
                    }
                })
            }
        createNotificationChannel()
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> exoPlayer.play()
            ACTION_PAUSE -> pause()
            ACTION_NEXT -> next()
            ACTION_PREVIOUS -> previous()
        }
        return START_NOT_STICKY
    }

    inner class PlayerBinder : Binder() {
        fun getService(): PlayerService = this@PlayerService
    }

    fun play(trackUrl: String) {
        val focusResult = audioManager.requestAudioFocus(focusRequest)
        if (focusResult != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        exoPlayer.setMediaItem(MediaItem.fromUri(trackUrl))
        exoPlayer.prepare()
        exoPlayer.play()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    fun pause() {
        exoPlayer.pause()
        stopForeground(STOP_FOREGROUND_DETACH)
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, buildNotification())
    }

    fun next() {
        exoPlayer.seekToNext()
    }

    fun previous() {
        exoPlayer.seekToPrevious()
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
    }

    private fun buildNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SoundFlux Player")
            .setContentText(if (state.value.isPlaying) "Playing" else "Paused")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(state.value.isPlaying)
            .addAction(android.R.drawable.ic_media_previous, "Previous", controlIntent(ACTION_PREVIOUS))
            .addAction(
                if (state.value.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (state.value.isPlaying) "Pause" else "Play",
                controlIntent(if (state.value.isPlaying) ACTION_PAUSE else ACTION_PLAY)
            )
            .addAction(android.R.drawable.ic_media_next, "Next", controlIntent(ACTION_NEXT))
            .build()
    }

    private fun controlIntent(action: String): PendingIntent =
        PendingIntent.getService(
            this,
            action.hashCode(),
            Intent(this, PlayerService::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SoundFlux Playback",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer.release()
        audioManager.abandonAudioFocusRequest(focusRequest)
    }

    companion object {
        private const val CHANNEL_ID = "soundflux.player"
        private const val NOTIFICATION_ID = 101
        private const val ACTION_PLAY = "soundflux.action.PLAY"
        private const val ACTION_PAUSE = "soundflux.action.PAUSE"
        private const val ACTION_NEXT = "soundflux.action.NEXT"
        private const val ACTION_PREVIOUS = "soundflux.action.PREVIOUS"
    }
}

data class PlayerState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val duration: Long = 0L,
    val position: Long = 0L
)

