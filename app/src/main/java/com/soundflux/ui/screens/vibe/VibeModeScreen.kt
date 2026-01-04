package com.soundflux.ui.screens.vibe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import com.soundflux.ui.components.VisualizerBars
import com.soundflux.ui.components.WaveSeekBar
import com.soundflux.ui.theme.SoundFluxThemeExtras
import kotlin.random.Random

@Composable
fun VibeModeRoute(
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableStateOf(0.4f) }
    val amplitudes = remember { List(40) { Random.nextFloat() } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backgroundGradient))
            .padding(horizontal = 32.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Vibe Mode", style = MaterialTheme.typography.headlineSmall.copy(color = Color.White))
        Text("Immersive minimal player", color = Color.White.copy(alpha = 0.7f))
        VisualizerBars(amplitudes = amplitudes, modifier = Modifier.fillMaxWidth().height(120.dp))
        WaveSeekBar(
            progress = progress,
            onProgressChange = { progress = it },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            isPlaying = isPlaying
        )
        IconButton(onClick = { isPlaying = !isPlaying }) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = "play pause",
                tint = Color.White
            )
        }
    }
}
