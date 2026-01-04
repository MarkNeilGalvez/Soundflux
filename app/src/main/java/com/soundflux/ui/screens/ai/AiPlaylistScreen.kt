package com.soundflux.ui.screens.ai

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soundflux.ai.playlist.ScoredSong
import com.soundflux.ui.components.CenteredButtonText
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.theme.SoundFluxThemeExtras
import kotlin.math.roundToInt

@Composable
fun AiPlaylistRoute(
    userId: String,
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AiPlaylistViewModel = viewModel(factory = AiPlaylistViewModel.factory(userId))
) {
    val state by viewModel.state.collectAsState()
    AiPlaylistScreen(
        state = state,
        onRetry = viewModel::refresh,
        onOpenDrawer = onOpenDrawer,
        modifier = modifier
    )
}

@Composable
fun AiPlaylistScreen(
    state: AiPlaylistUiState,
    onRetry: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var lastSuccessHash by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(state.error) {
        val errorMessage = state.error
        if (!errorMessage.isNullOrBlank()) {
            val result = snackbarHostState.showSnackbar(
                message = errorMessage,
                actionLabel = "Retry",
                withDismissAction = true,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRetry()
            }
        }
    }

    LaunchedEffect(state.isLoading, state.error, state.songs) {
        if (!state.isLoading && state.error == null && state.songs.isNotEmpty()) {
            val signature = state.songs.hashCode()
            if (lastSuccessHash != signature) {
                lastSuccessHash = signature
                Toast
                    .makeText(context, "AI mix retuned for you", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                NeonSnackbar(data = data)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.backgroundGradient))
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Header(onRetry = onRetry, onOpenDrawer = onOpenDrawer)
            AnimatedVisibility(
                visible = !state.isLoading,
                enter = fadeIn(animationSpec = tween(450)) + slideInVertically { it / 2 },
                exit = fadeOut(animationSpec = tween(200))
            ) {
                Insights(state)
            }
            if (state.isLoading) {
                LoadingInsightsPlaceholder()
            }
            Spacer(modifier = Modifier.height(8.dp))
            PlaylistContent(
                state = state,
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun Header(onRetry: () -> Unit, onOpenDrawer: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                shape = MaterialTheme.shapes.large
            ) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open navigation",
                        tint = Color.White
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI Playlist",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    text = "20-song mix generated using your listening DNA.",
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Row {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                shape = MaterialTheme.shapes.large
            ) {
                IconButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh playlist",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun Insights(
    state: AiPlaylistUiState
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Signals used",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    InsightChip(
                        title = "Top genres",
                        value = state.insights.topGenres
                            .takeIf { it.isNotEmpty() }
                            ?.joinToString { genre -> "${genre.genre} ${(genre.weight * 100).roundToInt()}%" }
                            ?: "Not enough data",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    InsightChip(
                        title = "Avg BPM",
                        value = "${state.insights.averageBpm} bpm",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    InsightChip(
                        title = "Recent plays",
                        value = "${state.insights.recentSample}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightChip(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
private fun LoadingInsightsPlaceholder() {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(18.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(3) {
                    ShimmerBox(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingPlaylistPlaceholder(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(4) {
            LoadingSongPlaceholder()
        }
    }
}

@Composable
private fun LoadingSongPlaceholder() {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(18.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerBox(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp),
                    cornerRadius = 12.dp
                )
                ShimmerBox(
                    modifier = Modifier
                        .width(64.dp)
                        .height(14.dp),
                    cornerRadius = 12.dp
                )
            }
        }
    }
}

@Composable
private fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp
) {
    val shimmerColors = listOf(
        Color.White.copy(alpha = 0.15f),
        Color.White.copy(alpha = 0.4f),
        Color.White.copy(alpha = 0.15f)
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing)
        ),
        label = "shimmerTranslate"
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 1000f, translateAnim - 1000f),
        end = Offset(translateAnim, translateAnim)
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
private fun PlaylistContent(
    state: AiPlaylistUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        state.isLoading -> LoadingPlaylistPlaceholder(modifier = modifier)

        state.error != null -> ErrorState(
            message = state.error,
            onRetry = onRetry,
            modifier = modifier
        )

        state.songs.isEmpty() -> EmptyState(
            onRetry = onRetry,
            modifier = modifier
        )

        else -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.songs.forEachIndexed { index, item ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(
                        animationSpec = tween(durationMillis = 300, delayMillis = index * 40)
                    ) + slideInVertically(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                        initialOffsetY = { it / 3 }
                    ) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    ),
                    exit = fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.9f)
                ) {
                    AiSongRow(
                        position = index + 1,
                        scoredSong = item,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun AiSongRow(
    position: Int,
    scoredSong: ScoredSong,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "$position. ${scoredSong.song.title}",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "${scoredSong.song.artist} • ${scoredSong.song.genre.ifBlank { "Unknown" }}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.75f))
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StatPill(
                    label = "Score",
                    value = "${(scoredSong.score * 100).roundToInt()}%"
                )
                StatPill(
                    label = "BPM",
                    value = scoredSong.song.bpm.takeIf { it > 0 }?.toString() ?: "—"
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String
) {
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Timeline,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.height(16.dp)
            )
            Text(
                text = "$label · $value",
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun NeonSnackbar(data: SnackbarData) {
    val palette = SoundFluxThemeExtras.neon
    Snackbar(
        containerColor = palette.glassBackground,
        contentColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        action = {
            data.visuals.actionLabel?.let { action ->
                TextButton(onClick = { data.performAction() }) {
                    CenteredButtonText(
                        text = action,
                        color = palette.accentGradient.last(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        },
        dismissAction = {
            if (data.visuals.withDismissAction) {
                TextButton(onClick = data::dismiss) {
                    CenteredButtonText(
                        text = "Dismiss",
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    ) {
        Text(
            text = data.visuals.message,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        NeonButton(text = "Try again", modifier = Modifier.fillMaxWidth(0.6f), onClick = onRetry)
    }
}

@Composable
private fun EmptyState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "We need more data to craft your mix.",
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        NeonButton(text = "Refresh now", modifier = Modifier.fillMaxWidth(0.6f), onClick = onRetry)
    }
}

