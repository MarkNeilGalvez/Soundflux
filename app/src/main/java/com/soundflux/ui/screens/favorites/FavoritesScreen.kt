package com.soundflux.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.soundflux.data.model.MediaTrack
import com.soundflux.player.PlaybackState
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.components.ScreenTopBar
import com.soundflux.ui.theme.SoundFluxThemeExtras

@Composable
fun FavoritesRoute(
    favorites: List<MediaTrack>,
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    val userLikes = favorites
    var sortOption by remember { mutableStateOf(SortOption.RECENT) }
    var filterGenre by remember { mutableStateOf<String?>(null) }
    val filtered = userLikes
        .filter { filterGenre == null || it.genre == filterGenre }
        .let { if (sortOption == SortOption.AZ) it.sortedBy { song -> song.title } else it }

    val subtitle = remember(sortOption, filterGenre) {
        buildString {
            append(
                if (sortOption == SortOption.RECENT) "Sorted by recent" else "Sorted A-Z"
            )
            filterGenre?.let {
                append(" • Filter: $it")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backgroundGradient))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ScreenTopBar(
            title = "Liked songs",
            subtitle = subtitle,
            navigationIcon = Icons.Rounded.Menu,
            onNavigationClick = onOpenDrawer,
            actionContent = {
                FavoritesTopBarActions(
                    sortOption = sortOption,
                    onSortChange = { sortOption = it },
                    filterGenre = filterGenre,
                    onFilterChange = { filterGenre = it }
                )
            }
        )
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No liked songs yet.\nTap the heart on any track to save it here.",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { song ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(song.title, style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                                Text("${song.artist} • ${song.genre}", color = Color.White.copy(alpha = 0.7f))
                            }
                            Text(PlaybackState.formatMillisStatic(song.durationMs), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

private enum class SortOption { RECENT, AZ }

@Composable
private fun RowScope.FavoritesTopBarActions(
    sortOption: SortOption,
    onSortChange: (SortOption) -> Unit,
    filterGenre: String?,
    onFilterChange: (String?) -> Unit
) {
    var sortMenu by remember { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }

    Spacer(Modifier.width(4.dp))
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = MaterialTheme.shapes.large
    ) {
        IconButton(onClick = { sortMenu = true }) {
            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort", tint = Color.White)
            DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                DropdownMenuItem(text = { Text("Recent") }, onClick = {
                    onSortChange(SortOption.RECENT)
                    sortMenu = false
                })
                DropdownMenuItem(text = { Text("A-Z") }, onClick = {
                    onSortChange(SortOption.AZ)
                    sortMenu = false
                })
            }
        }
    }
    Spacer(Modifier.width(4.dp))
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        shape = MaterialTheme.shapes.large
    ) {
        IconButton(onClick = { filterMenu = true }) {
            Icon(Icons.Rounded.FilterList, contentDescription = "Filter", tint = Color.White)
            DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }) {
                DropdownMenuItem(text = { Text("All genres") }, onClick = {
                    onFilterChange(null)
                    filterMenu = false
                })
                listOf("Synthwave", "Chill", "Bass").forEach { genre ->
                    DropdownMenuItem(text = { Text(genre) }, onClick = {
                        onFilterChange(genre)
                        filterMenu = false
                    })
                }
            }
        }
    }
}
