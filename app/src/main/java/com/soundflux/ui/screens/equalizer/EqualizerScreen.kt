package com.soundflux.ui.screens.equalizer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.theme.SoundFluxThemeExtras

@Composable
fun EqualizerRoute(
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    val sliders = remember {
        mutableStateListOf(
            FrequencySlider("60 Hz", mutableStateOf(0.4f)),
            FrequencySlider("230 Hz", mutableStateOf(0.55f)),
            FrequencySlider("910 Hz", mutableStateOf(0.7f)),
            FrequencySlider("3.6 kHz", mutableStateOf(0.6f)),
            FrequencySlider("14 kHz", mutableStateOf(0.5f))
        )
    }
    val presets = listOf("Bass Boost", "Acoustic", "Gaming", "Podcast")
    var selectedPreset by remember { mutableStateOf(presets.first()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backgroundGradient))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Equalizer", color = Color.White)
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Frequency sliders", color = Color.White)
                sliders.forEach { slider ->
                    Text(slider.label, color = Color.White.copy(alpha = 0.7f))
                    Slider(
                        value = slider.value.value,
                        onValueChange = { slider.value.value = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Presets", color = Color.White)
                presets.forEach { preset ->
                    val selected = preset == selectedPreset
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                        modifier = Modifier.fillMaxWidth().clickable { selectedPreset = preset }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(preset, color = Color.White)
                            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

private data class FrequencySlider(
    val label: String,
    val value: MutableState<Float>
)
