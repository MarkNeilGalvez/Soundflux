package com.soundflux.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.soundflux.data.model.MediaTrack
import com.soundflux.player.PlaybackState
import com.soundflux.ui.components.ScreenTopBar
import com.soundflux.ui.theme.SoundFluxThemeExtras

@Composable
fun AllSongsRoute(
    tracks: List<MediaTrack>,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onTrackSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    var query by rememberSaveable { mutableStateOf("") }
    var selectedGenre by rememberSaveable { mutableStateOf("All") }
    var sortOption by rememberSaveable { mutableStateOf(SongSortOption.TITLE) }

    val genreOptions = remember(tracks) {
        listOf("All") + tracks.map { it.genre }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val filteredSongs = remember(tracks, query, selectedGenre, sortOption) {
        tracks
            .filter { track ->
                query.isBlank() ||
                    track.title.contains(query, ignoreCase = true) ||
                    track.artist.contains(query, ignoreCase = true)
            }
            .filter { track ->
                selectedGenre == "All" || track.genre.equals(selectedGenre, ignoreCase = true)
            }
            .let { sortOption.sort(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.backgroundGradient.first())
    ) {
        ScreenTopBar(
            title = "All songs",
            navigationIcon = Icons.Rounded.ArrowBack,
            onNavigationClick = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search songs or artists") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Sort by",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.8f))
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SongSortOption.values()) { option ->
                    FilterChip(
                        selected = option == sortOption,
                        onClick = { sortOption = option },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accentGradient.first(),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Filter by genre",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.8f))
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(genreOptions) { genre ->
                    FilterChip(
                        selected = genre == selectedGenre,
                        onClick = { selectedGenre = genre },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primaryGradient.first(),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredSongs, key = { it.id }) { track ->
                SongListRow(
                    track = track,
                    isNowPlaying = track.id == playbackState.songId,
                    onClick = { onTrackSelected(track.id) }
                )
            }
            if (filteredSongs.isEmpty()) {
                item {
                    Text(
                        text = "No songs match your filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SongListRow(
    track: MediaTrack,
    isNowPlaying: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                    if (isNowPlaying) {
                        NowPlayingBadge()
                    }
                }
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f)),
                    maxLines = 1
                )
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = PlaybackState.formatMillisStatic(track.durationMs),
                    style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = 0.7f))
                )
                Text(
                    text = track.genre,
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                )
            }
        }
    }
}

@Composable
private fun NowPlayingBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
    ) {
        Text(
            text = "Now playing",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

private enum class SongSortOption(val label: String) {
    TITLE("Title A-Z"),
    ARTIST("Artist A-Z"),
    DURATION("Duration ↑");

    fun sort(items: List<MediaTrack>): List<MediaTrack> = when (this) {
        TITLE -> items.sortedBy { it.title.lowercase() }
        ARTIST -> items.sortedBy { it.artist.lowercase() }
        DURATION -> items.sortedBy { it.durationMs }
    }
}

