package com.soundflux.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soundflux.player.PlaybackState
import com.soundflux.ui.media.HomeUiState
import com.soundflux.ui.components.GradientText
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.components.ScreenTopBar
import com.soundflux.ui.components.TopBarAction
import com.soundflux.ui.theme.SoundFluxThemeExtras

@Composable
fun HomeRoute(
    state: HomeUiState,
    playbackState: PlaybackState,
    onTrackSelected: (String) -> Unit,
    onAllSongsClick: () -> Unit,
    onOpenDrawer: () -> Unit,
    onPlayerClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPlaylistClick: (String) -> Unit = {},
    onUploadClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onVibeModeClick: () -> Unit,
    onEqualizerClick: () -> Unit,
    onAiPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    val featuredPlaylists = remember(state.featured, onPlaylistClick) {
        state.featured.map { highlight ->
            HomeMediaItem(
                id = highlight.id,
                title = highlight.title,
                subtitle = highlight.subtitle,
                gradient = highlight.gradient.toColorList(palette.primaryGradient),
                onClick = { onPlaylistClick(highlight.id) }
            )
        }
    }
    val trendingSongs = remember(state.trendingSongs, onTrackSelected) {
        state.trendingSongs.map { song ->
            HomeMediaItem(
                id = song.id,
                title = song.title,
                subtitle = song.subtitle,
                gradient = song.gradient.toColorList(palette.accentGradient),
                onClick = { onTrackSelected(song.id) }
            )
        }
    }
    val newReleases = remember(state.newReleases, onTrackSelected) {
        state.newReleases.map { song ->
            HomeMediaItem(
                id = song.id,
                title = song.title,
                subtitle = song.subtitle,
                gradient = song.gradient.toColorList(palette.accentGradient),
                onClick = { onTrackSelected(song.id) }
            )
        }
    }
    val allSongs = remember(state.allSongs, onTrackSelected, playbackState.songId) {
        state.allSongs.map { song ->
            val isNowPlaying = playbackState.songId == song.id
            HomeMediaItem(
                id = song.id,
                title = song.title,
                subtitle = song.subtitle,
                gradient = song.gradient.toColorList(palette.accentGradient),
                onClick = { onTrackSelected(song.id) },
                badgeLabel = if (isNowPlaying) "Now playing" else null
            )
        }
    }
    val personalPicks = remember(state.personalMixes, onTrackSelected) {
        state.personalMixes.map { mix ->
            HomeMediaItem(
                id = mix.id,
                title = mix.title,
                subtitle = mix.subtitle,
                gradient = mix.gradient.toColorList(palette.primaryGradient),
                onClick = { onTrackSelected(mix.id) }
            )
        }
    }
    val quickLinks = remember {
        listOf(
            HomeQuickLink("AI Playlist", "Fresh blend", Icons.Rounded.AutoAwesome, onAiPlaylistClick),
            HomeQuickLink("Upload", "Share now", Icons.Rounded.Send, onUploadClick),
            HomeQuickLink("Favorites", "Saved gems", Icons.Rounded.Favorite, onFavoritesClick),
            HomeQuickLink("Equalizer", "Tune mix", Icons.Rounded.GraphicEq, onEqualizerClick),
            HomeQuickLink("Profile", "Your identity", Icons.Rounded.Person, onProfileClick)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.backgroundGradient.first())
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ScreenTopBar(
            title = "Home",
            navigationIcon = Icons.Rounded.Menu,
            onNavigationClick = onOpenDrawer,
            actions = listOf(
                TopBarAction(
                    icon = Icons.Rounded.Search,
                    contentDescription = "Search",
                    onClick = onSearchClick
                )
            )
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                ShortcutHub(
                    playbackState = playbackState,
                    onPlayerClick = onPlayerClick,
                    onFavoritesClick = onFavoritesClick,
                    onUploadClick = onUploadClick
                )
            }
            item {
                SectionHeader(
                    title = "Made for you",
                    subtitle = "Get better recommendations the more you listen."
                )
                NeonCardRow(items = featuredPlaylists)
            }
            item {
                SectionHeader(
                    title = "Personal mixes",
                    subtitle = "Jump back into curated picks."
                )
                NeonCardRow(items = personalPicks)
            }
            item {
                SectionHeader(
                    title = "Trending songs",
                    subtitle = "What the community can't stop looping."
                )
                NeonCardRow(items = trendingSongs)
            }
            item {
                SectionHeader(
                    title = "New releases",
                    subtitle = "Fresh drops from SoundFlux creators."
                )
                NeonCardRow(items = newReleases)
            }
            if (allSongs.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "All songs",
                        subtitle = "Every track in your offline catalog.",
                        actionLabel = "View all",
                        onActionClick = onAllSongsClick
                    )
                    NeonCardRow(items = allSongs)
                }
            }
        }
    }
}

@Composable
private fun RowActions(
    onSearchClick: () -> Unit,
    onVibeModeClick: () -> Unit,
    onAiPlaylistClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionButton(
            icon = Icons.Rounded.Search,
            onClick = onSearchClick,
            modifier = Modifier.weight(1f)
        )
        ActionButton(
            icon = Icons.Rounded.GraphicEq,
            onClick = onVibeModeClick,
            modifier = Modifier.weight(1f)
        )
        ActionButton(
            icon = Icons.Rounded.AutoAwesome,
            onClick = onAiPlaylistClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = Color.White.copy(alpha = 0.2f), // Light blue/white background for visibility
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun NeonCardRow(items: List<HomeMediaItem>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items, key = { it.id }) { item ->
            NeonMediaCard(item)
        }
    }
}

@Composable
private fun QuickLinkRow(links: List<HomeQuickLink>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(links, key = { it.title }) { link ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(300, delayMillis = links.indexOf(link) * 50)) +
                    slideInHorizontally(
                        initialOffsetX = { it / 3 },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) +
                    scaleIn(
                        initialScale = 0.8f,
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    ),
                exit = fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.8f)
            ) {
                QuickLinkCard(link)
            }
        }
    }
}

@Composable
private fun ShortcutHub(
    playbackState: PlaybackState,
    onPlayerClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onUploadClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.White // White card background as shown in design
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Shortcut hub",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.Black // Black text on white background
            )
            MiniPlayerCard(
                playbackState = playbackState,
                onPlayerClick = onPlayerClick
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ShortcutButton(
                    label = "Favorites",
                    icon = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f),
                    onClick = onFavoritesClick
                )
                ShortcutButton(
                    label = "Upload",
                    icon = Icons.Rounded.Send,
                    modifier = Modifier.weight(1f),
                    onClick = onUploadClick
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerCard(
    playbackState: PlaybackState,
    onPlayerClick: () -> Unit
) {
    val palette = SoundFluxThemeExtras.neon
    val title = playbackState.title.ifBlank { "Straight Outta Compton" }
    val artist = playbackState.artist.ifBlank { "N.W.A" }
    // Pill-shaped gradient card - horizontal elongated shape
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp)) // More rounded for pill shape
            .clickable { onPlayerClick() },
        color = Color.Transparent,
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(palette.accentGradient)) // Pink-to-orange gradient
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "by $artist",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Icon(
                imageVector = Icons.Rounded.QueueMusic,
                contentDescription = "Open player",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun ShortcutButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "shortcutScale"
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        color = Color(0xFFF5F5F5) // Light gray background for white card
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = label, 
                tint = Color.Black.copy(alpha = 0.7f), // Dark icon on light background
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label, 
                color = Color.Black.copy(alpha = 0.8f), // Dark text on light background
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
private fun QuickLinkCard(link: HomeQuickLink) {
    val palette = SoundFluxThemeExtras.neon
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "quickLinkScale"
    )

    Surface(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(interactionSource = interactionSource, indication = null) { link.onClick() },
        color = palette.glassBackground.copy(alpha = 0.8f), // More visible dark background
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.15f) // More visible icon background
            ) {
                Icon(
                    imageVector = link.icon,
                    contentDescription = link.title,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp)
                )
            }
            Column {
                Text(
                    text = link.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White // Ensure white text is fully visible
                )
                Text(
                    text = link.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f) // Better contrast for subtitle
                )
            }
        }
    }
}

@Immutable
private data class HomeQuickLink(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Immutable
private data class HomeMediaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val gradient: List<Color>,
    val onClick: () -> Unit,
    val badgeLabel: String? = null
)

@Composable
private fun NeonMediaCard(item: HomeMediaItem) {
    val transition = rememberInfiniteTransition(label = "mediaGlow")
    val glow by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .width(220.dp)
            .height(150.dp)
            .shadow(20.dp, shape = shape, ambientColor = item.gradient.first().copy(alpha = glow))
            .clip(shape)
            .background(Brush.linearGradient(item.gradient))
            .clickable { item.onClick() }
            .padding(16.dp)
    ) {
        if (!item.badgeLabel.isNullOrBlank()) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
            ) {
                Text(
                    text = item.badgeLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Surface(
                modifier = Modifier,
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.2f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.height(16.dp)
                    )
                    Text(
                        text = "Neon pick",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = Color.White
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

private fun List<Long>.toColorList(fallback: List<Color>): List<Color> =
    if (isEmpty()) {
        fallback
    } else {
        map { value ->
            val argb = (value and 0xFFFFFFFF)
            Color(argb.toInt())
        }
    }
