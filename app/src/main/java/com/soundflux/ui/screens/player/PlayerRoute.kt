package com.soundflux.ui.screens.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.soundflux.R
import com.soundflux.player.SharedPlayerManager

@Composable
fun PlayerRoute(
    isLiked: Boolean,
    onToggleLike: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(context) {
        SharedPlayerManager.ensureDefaultTrack(context)
    }

    val playbackState by SharedPlayerManager.state.collectAsState()
    val progress = playbackState.progress
    val isPlaying = playbackState.isPlaying
    var volume by remember { mutableFloatStateOf(0.5f) }
    val lyrics = remember {
        listOf(
            "[00:12] Inhale the neon air",
            "[00:24] Pulse aligned with midnight glare",
            "[00:38] Frequencies collide",
            "[00:52] We orbit in stereo tides",
            "[01:08] Gravity in ultraviolet",
            "[01:26] Synth horizons, stay beside it",
            "[01:43] Drop suspended, lights ignite",
            "[02:01] Hold the moment through the night"
        )
    }

    PlayerScreen(
        state = PlayerUiState(
            title = playbackState.title.ifBlank { "Straight Outta Compton" },
            artist = playbackState.artist.ifBlank { "N.W.A" },
            album = playbackState.album.ifBlank { "Straight Outta Compton" },
            durationText = playbackState.durationText,
            currentTimeText = playbackState.currentTimeText,
            painter = painterResource(id = playbackState.artworkResId),
            lyrics = lyrics
        ),
        progress = progress,
        isPlaying = isPlaying,
        isLiked = isLiked,
        volume = volume,
        onBack = onBack,
        onProgressChange = { value ->
            SharedPlayerManager.seekToFraction(value)
        },
        onPlayPause = { SharedPlayerManager.togglePlayPause() },
        onNext = {
            SharedPlayerManager.playNext(context)
        },
        onPrevious = {
            SharedPlayerManager.playPrevious(context)
        },
        onToggleLike = onToggleLike,
        onQueueClick = {},
        onVolumeChange = { value ->
            volume = value.coerceIn(0f, 1f)
            SharedPlayerManager.setVolume(volume)
        },
        modifier = modifier
    )
}
