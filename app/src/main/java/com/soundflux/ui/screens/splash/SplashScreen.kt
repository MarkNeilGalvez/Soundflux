package com.soundflux.ui.screens.splash

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.soundflux.ui.components.GradientText
import com.soundflux.ui.components.VisualizerBars
import com.soundflux.ui.theme.SoundFluxThemeExtras
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashRoute(
    shouldShowIntro: Boolean,
    isPreferenceLoaded: Boolean,
    isLoggedIn: Boolean,
    onIntro: () -> Unit,
    onLogin: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
    splashDurationMillis: Long = 2200L
) {
    val palette = SoundFluxThemeExtras.neon
    val infiniteTransition = rememberInfiniteTransition(label = "splashPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val orbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    val introState by animateFloatAsState(
        targetValue = if (shouldShowIntro) 1f else 0f,
        animationSpec = tween(600),
        label = "introState"
    )
    val amplitudes = remember {
        List(24) { Random.nextFloat().coerceIn(0.2f, 1f) }
    }

    LaunchedEffect(isPreferenceLoaded, shouldShowIntro, isLoggedIn) {
        if (!isPreferenceLoaded) return@LaunchedEffect
        delay(splashDurationMillis)
        when {
            isLoggedIn -> onHome() // User already logged in, go to home
            shouldShowIntro -> onIntro() // Show intro for new users
            else -> onLogin() // Show login for returning users
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backgroundGradient)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp)
        ) {
            val radius = size.minDimension / 3
            drawCircle(
                brush = Brush.radialGradient(palette.primaryGradient),
                radius = radius * pulse,
                center = center,
                alpha = glowAlpha
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = radius * 1.35f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            val orbitRadius = radius * 1.5f
            val orbitX = center.x + orbitRadius * cos(Math.toRadians(orbit.toDouble())).toFloat()
            val orbitY = center.y + orbitRadius * sin(Math.toRadians(orbit.toDouble())).toFloat()
            drawCircle(
                color = palette.accentGradient.last(),
                radius = 12.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(orbitX, orbitY)
            )
        }

        Column(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.25f))
                .padding(horizontal = 32.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GradientText(
                text = "SoundFlux",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                gradient = palette.primaryGradient
            )
            GradientText(
                text = if (introState > 0.5f) "Igniting Vibes" else "Ready to Stream",
                style = MaterialTheme.typography.titleMedium,
                gradient = palette.accentGradient
            )
            Spacer(modifier = Modifier.height(16.dp))
            VisualizerBars(
                amplitudes = amplitudes,
                modifier = Modifier
                    .fillMaxWidth(fraction = 0.75f)
                    .height(56.dp)
            )
        }
    }
}

