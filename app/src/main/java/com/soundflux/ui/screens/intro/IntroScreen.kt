package com.soundflux.ui.screens.intro

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soundflux.ui.components.CenteredButtonText
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.components.GradientText
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.components.NeonLogoMark
import com.soundflux.ui.components.VisualizerBars
import com.soundflux.ui.theme.SoundFluxThemeExtras
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class IntroSlide(
    val title: String,
    val description: String,
    val mantra: String,
    val background: List<Color>,
    val accent: List<Color>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IntroRoute(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slides = remember {
        listOf(
            IntroSlide(
                title = "Hyper-curated vibes",
                description = "AI-curated playlists adapt to your energy in real time.",
                mantra = "Feel the algorithm breathe.",
                background = listOf(Color(0xFF050014), Color(0xFF1B0045)),
                accent = listOf(Color(0xFF14F1FF), Color(0xFF2D8CFF))
            ),
            IntroSlide(
                title = "Immersive listening",
                description = "Glowing visuals, tactile controls, and a sound-reactive UI.",
                mantra = "Hear the light. See the bass.",
                background = listOf(Color(0xFF120026), Color(0xFF3A015C)),
                accent = listOf(Color(0xFFFF3CAC), Color(0xFFFFB86C))
            ),
            IntroSlide(
                title = "Creators unleashed",
                description = "Upload tracks, build fandoms, and drop exclusives instantly.",
                mantra = "Broadcast your pulse.",
                background = listOf(Color(0xFF0A0F2F), Color(0xFF240046)),
                accent = listOf(Color(0xFF00FFA3), Color(0xFFB5FF00))
            )
        )
    }

    val pagerState = rememberPagerState(initialPage = 0) { slides.size }
    val scope = rememberCoroutineScope()
    val palette = SoundFluxThemeExtras.neon

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(slides[pagerState.currentPage].background))
    ) {
        IntroBackdrop(
            modifier = Modifier.fillMaxSize(),
            accent = slides[pagerState.currentPage].accent
        )

        NeonLogoMark(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(24.dp)
                .size(72.dp),
            pulse = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                IntroSlideCard(
                    slide = slides[page],
                    isActive = pagerState.currentPage == page
                )
            }

            Spacer(Modifier.height(32.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PageIndicators(
                    count = slides.size,
                    current = pagerState.currentPage,
                    accent = slides[pagerState.currentPage].accent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinished, modifier = Modifier.weight(1f)) {
                        CenteredButtonText(
                            text = "Skip",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    NeonButton(
                        text = if (pagerState.currentPage == slides.lastIndex) "Let's Vibe" else "Next",
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    ) {
                        if (pagerState.currentPage == slides.lastIndex) {
                            onFinished()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    }
                }
            }
        }

        GradientText(
            text = "SoundFlux OS",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
                .alpha(0.4f),
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
            gradient = palette.accentGradient
        )
    }
}

@Composable
private fun IntroSlideCard(slide: IntroSlide, isActive: Boolean) {
    val palette = SoundFluxThemeExtras.neon
    val amplitudes = remember {
        List(20) { 0.4f + Random.nextFloat() * 0.6f }
    }
    val highlightAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.35f,
        animationSpec = tween(600),
        label = "highlightAlpha"
    )

    GlassCard(
        modifier = Modifier.fillMaxHeight(),
        cornerRadius = 32.dp
    ) {
        GradientText(
            text = slide.title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            gradient = slide.accent
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = slide.description,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Start
        )
        Spacer(Modifier.height(24.dp))
        VisualizerBars(
            amplitudes = amplitudes,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            barWidth = 8.dp,
            barSpacing = 6.dp
        )
        Spacer(Modifier.height(24.dp))
        GradientText(
            text = slide.mantra.uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
            gradient = palette.accentGradient,
            modifier = Modifier.alpha(highlightAlpha)
        )
    }
}

@Composable
private fun PageIndicators(
    count: Int,
    current: Int,
    accent: List<Color>
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            val progress by animateFloatAsState(
                targetValue = if (index == current) 1f else 0f,
                animationSpec = tween(500),
                label = "indicator"
            )
            val width by animateDpAsState(
                targetValue = if (index == current) 56.dp else 18.dp,
                animationSpec = tween(500),
                label = "indicatorWidth"
            )
            val indicatorBrush = if (index == current) {
                Brush.horizontalGradient(accent)
            } else {
                Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.1f)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(indicatorBrush)
                    .height(8.dp)
                    .width(width)
                    .alpha(0.5f + 0.5f * progress)
            )
        }
    }
}

@Composable
private fun IntroBackdrop(
    modifier: Modifier,
    accent: List<Color>
) {
    val transition = rememberInfiniteTransition(label = "introBackdrop")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val path = Path()
        val waveHeight = height * 0.2f
        path.moveTo(0f, height)
        for (i in 0..60) {
            val fraction = i / 60f
            val x = width * fraction
            val y = height * 0.75f + sin((fraction + wavePhase) * PI).toFloat() * waveHeight
            path.lineTo(x, y)
        }
        path.lineTo(width, height)
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(accent),
            alpha = 0.35f
        )

        drawCircle(
            brush = Brush.radialGradient(accent),
            radius = width * 0.35f,
            center = Offset(width * 0.2f, height * 0.25f),
            alpha = 0.45f
        )
        drawCircle(
            brush = Brush.radialGradient(accent.reversed()),
            radius = width * 0.25f,
            center = Offset(width * 0.8f, height * 0.1f),
            alpha = 0.35f
        )
    }
}
