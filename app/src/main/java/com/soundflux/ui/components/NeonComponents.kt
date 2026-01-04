package com.soundflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.soundflux.ui.theme.SoundFluxThemeExtras
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeonButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable (() -> Unit))? = null,
    onClick: () -> Unit
) {
    val palette = SoundFluxThemeExtras.neon
    val infiniteTransition = rememberInfiniteTransition(label = "neonGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val shape = RoundedCornerShape(28.dp)
    val backgroundBrush = Brush.linearGradient(palette.primaryGradient)

    Surface(
        modifier = modifier
            .shadow(elevation = 24.dp, shape = shape, clip = false, ambientColor = palette.glowColor.copy(alpha = glowAlpha))
            .clip(shape)
            .background(Color.Transparent),
        shape = shape,
        border = BorderStroke(1.5.dp, Brush.linearGradient(palette.borderGradient)),
        color = Color.Transparent,
        onClick = onClick,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundBrush)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            icon?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.weight(1f, fill = true),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CenteredButtonText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    style: TextStyle = MaterialTheme.typography.bodyMedium
) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(),
        color = color,
        style = style,
        textAlign = TextAlign.Center
    )
}

@Composable
fun NeonLogoMark(
    modifier: Modifier = Modifier,
    pulse: Boolean = true,
    logoSize: Dp = 96.dp
) {
    val palette = SoundFluxThemeExtras.neon
    val transition = rememberInfiniteTransition(label = "logoPulse")
    val pulseScale by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoGlow"
    )
    val shape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .size(logoSize)
            .graphicsLayer {
                if (pulse) {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
            }
            .shadow(
                elevation = 32.dp,
                shape = shape,
                clip = false,
                ambientColor = palette.glowColor.copy(alpha = glowAlpha)
            )
            .clip(shape)
            .background(Brush.linearGradient(palette.primaryGradient))
            .border(BorderStroke(2.dp, Brush.linearGradient(palette.borderGradient)), shape)
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val strokeWidth = size.minDimension.coerceAtLeast(1f) * 0.08f
            val arcStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            drawArc(
                brush = Brush.sweepGradient(palette.accentGradient),
                startAngle = 210f,
                sweepAngle = 120f,
                useCenter = false,
                style = arcStroke
            )
            drawArc(
                brush = Brush.sweepGradient(palette.accentGradient.reversed()),
                startAngle = 30f,
                sweepAngle = 120f,
                useCenter = false,
                style = arcStroke
            )

            val wavePath = Path().apply {
                val width = size.width
                val height = size.height
                moveTo(width * 0.15f, height * 0.35f)
                cubicTo(
                    width * 0.35f,
                    height * 0.15f,
                    width * 0.65f,
                    height * 0.55f,
                    width * 0.85f,
                    height * 0.35f
                )
                cubicTo(
                    width * 0.6f,
                    height * 0.75f,
                    width * 0.4f,
                    height * 0.45f,
                    width * 0.2f,
                    height * 0.75f
                )
            }
            drawPath(
                path = wavePath,
                brush = Brush.linearGradient(palette.accentGradient),
                style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun GradientText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    gradient: List<Color> = SoundFluxThemeExtras.neon.primaryGradient,
    textAlign: TextAlign? = null
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(brush = Brush.linearGradient(gradient)),
        textAlign = textAlign
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    blurShadow: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = SoundFluxThemeExtras.neon
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(blurShadow, shape = shape, clip = false, ambientColor = palette.glowColor.copy(alpha = 0.4f))
            .border(BorderStroke(1.dp, palette.glassBorder), shape)
            .clip(shape),
        color = palette.glassBackground,
        shape = shape,
        tonalElevation = 0.dp,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .padding(20.dp),
            content = content
        )
    }
}

@Stable
data class NeonBottomBarItem(
    val route: String,
    val label: String,
    val icon: Painter
)

@Composable
fun AnimatedBottomBar(
    items: List<NeonBottomBarItem>,
    selectedRoute: String,
    onItemSelected: (NeonBottomBarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    val shape = RoundedCornerShape(28.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(shape),
        color = palette.glassBackground,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEach { item ->
                val isSelected = item.route == selectedRoute
                val selectionProgress by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = tween(450, easing = FastOutSlowInEasing),
                    label = "selectionProgress"
                )
                val buttonBrush = Brush.linearGradient(
                    colors = if (isSelected) palette.primaryGradient else listOf(
                        Color.White.copy(alpha = 0.1f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(buttonBrush)
                        .border(
                            BorderStroke(1.dp, palette.glowColor.copy(alpha = selectionProgress * 0.8f)),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(vertical = 10.dp)
                        .clickable(enabled = true) { onItemSelected(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = item.icon,
                            contentDescription = item.label,
                            tint = Color.White.copy(alpha = 0.7f + (0.3f * selectionProgress)),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.5f + 0.5f * selectionProgress)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VisualizerBars(
    amplitudes: List<Float>,
    modifier: Modifier = Modifier,
    barWidth: Dp = 6.dp,
    barSpacing: Dp = 4.dp
) {
    if (amplitudes.isEmpty()) return
    val palette = SoundFluxThemeExtras.neon
    val transition = rememberInfiniteTransition(label = "visualizer")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        val widthPx = barWidth.toPx()
        val spacingPx = barSpacing.toPx()
        val totalWidth = amplitudes.size * (widthPx + spacingPx)
        val startX = (size.width - totalWidth).coerceAtLeast(0f) / 2f

        amplitudes.forEachIndexed { index, amplitude ->
            val normalizedAmplitude = amplitude.coerceIn(0f, 1f)
            val animated = 0.35f + 0.65f * abs(sin(wavePhase + index * 0.35f).toFloat())
            val barHeight = size.height * normalizedAmplitude * animated
            val x = startX + index * (widthPx + spacingPx)
            drawRoundRect(
                brush = Brush.verticalGradient(palette.accentGradient),
                topLeft = Offset(x, (size.height - barHeight) / 2f),
                size = Size(widthPx, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(widthPx / 2)
            )
        }
    }
}

@Composable
fun WaveSeekBar(
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true
) {
    val palette = SoundFluxThemeExtras.neon
    val transition = rememberInfiniteTransition(label = "waveSeek")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    val newProgress = (offset.x / width).coerceIn(0f, 1f)
                    onProgressChange(newProgress)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    val newProgress = (change.position.x / width).coerceIn(0f, 1f)
                    onProgressChange(newProgress)
                    @Suppress("DEPRECATION")
                    change.consumeAllChanges()
                }
            }
    ) {
        val baseline = size.height / 2f
        val amplitude = size.height * 0.25f
        val wavePath = Path()
        val segments = 160
        val effectivePhase = if (isPlaying) phase else 0f
        for (i in 0..segments) {
            val x = i / segments.toFloat() * size.width
            val y = baseline + amplitude * sin((x / size.width) * 2 * PI + effectivePhase).toFloat()
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        drawPath(
            path = wavePath,
            brush = Brush.horizontalGradient(palette.primaryGradient),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )

        val progressX = progress.coerceIn(0f, 1f) * size.width
        drawLine(
            brush = Brush.horizontalGradient(palette.accentGradient),
            start = Offset(0f, baseline),
            end = Offset(progressX, baseline),
            strokeWidth = 8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = palette.accentGradient.last(),
            radius = 12.dp.toPx(),
            center = Offset(progressX, baseline)
        )
    }
}

@Composable
fun ParallaxImage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    parallaxDepth: Dp = 24.dp,
    showGlow: Boolean = true
) {
    val palette = SoundFluxThemeExtras.neon
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val shape = RoundedCornerShape(28.dp)
    val glowAlpha by animateFloatAsState(
        targetValue = if (showGlow) 1f else 0f,
        animationSpec = tween(1200),
        label = "parallaxGlow"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(palette.backgroundGradient))
            .border(BorderStroke(1.dp, palette.glassBorder), shape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        scope.launch {
                            offsetX.animateTo(0f, animationSpec = tween(900))
                        }
                        scope.launch {
                            offsetY.animateTo(0f, animationSpec = tween(900))
                        }
                    }
                ) { change, dragAmount ->
                    @Suppress("DEPRECATION")
                    change.consumeAllChanges()
                    val width = size.width.takeIf { it > 0 } ?: return@detectDragGestures
                    val height = size.height.takeIf { it > 0 } ?: return@detectDragGestures
                    scope.launch {
                        val delta = dragAmount.x / width
                        offsetX.snapTo((offsetX.value + delta).coerceIn(-1f, 1f))
                    }
                    scope.launch {
                        val delta = dragAmount.y / height
                        offsetY.snapTo((offsetY.value + delta).coerceIn(-1f, 1f))
                    }
                }
            }
            .shadow(30.dp, shape = shape, clip = false, ambientColor = palette.glowColor.copy(alpha = glowAlpha * 0.6f))
    ) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val depthPx = parallaxDepth.toPx()
                    translationX = offsetX.value * depthPx
                    translationY = offsetY.value * depthPx
                    shadowElevation = 18f
                },
            contentScale = ContentScale.Crop
        )
    }
}

