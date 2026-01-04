package com.soundflux.ui.screens.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soundflux.data.room.DownloadedPlaylistEntity
import com.soundflux.data.room.OfflineSongEntity
import kotlin.random.Random

@Composable
fun DownloadsRoute(
    userId: String,
    modifier: Modifier = Modifier,
    viewModel: DownloadManagerViewModel = viewModel(factory = DownloadManagerViewModel.provideFactory(userId))
) {
    val songs by viewModel.offlineSongs.collectAsStateWithLifecycle()
    val playlists by viewModel.downloadedPlaylists.collectAsStateWithLifecycle()

    DownloadsScreen(
        songs = songs,
        playlists = playlists,
        modifier = modifier,
        onRemoveSong = viewModel::deleteOfflineSong,
        onToggleFavorite = viewModel::toggleFavorite,
        onRemovePlaylist = viewModel::deleteDownloadedPlaylist
    )
}

@Composable
fun DownloadsScreen(
    songs: List<OfflineSongEntity>,
    playlists: List<DownloadedPlaylistEntity>,
    modifier: Modifier = Modifier,
    onRemoveSong: (String) -> Unit = {},
    onToggleFavorite: (OfflineSongEntity) -> Unit = {},
    onRemovePlaylist: (String) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF12002F),
                        Color(0xFF24005A),
                        Color(0xFF05000A)
                    )
                )
            )
            .padding(16.dp)
    ) {
        if (songs.isEmpty() && playlists.isEmpty()) {
            EmptyDownloadsState()
        } else {
            DownloadsList(
                songs = songs,
                playlists = playlists,
                onRemoveSong = onRemoveSong,
                onToggleFavorite = onToggleFavorite,
                onRemovePlaylist = onRemovePlaylist
            )
        }
    }
}

@Composable
private fun DownloadsList(
    songs: List<OfflineSongEntity>,
    playlists: List<DownloadedPlaylistEntity>,
    onRemoveSong: (String) -> Unit,
    onToggleFavorite: (OfflineSongEntity) -> Unit,
    onRemovePlaylist: (String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle(title = "Offline Songs (${songs.size})") }
        if (songs.isEmpty()) {
            item {
                EmptyChip(text = "No offline songs yet")
            }
        } else {
            items(songs, key = { it.songId }) { song ->
                OfflineSongCard(
                    song = song,
                    onRemove = { onRemoveSong(song.songId) },
                    onToggleFavorite = { onToggleFavorite(song) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionTitle(title = "Downloaded Playlists (${playlists.size})")
        }

        if (playlists.isEmpty()) {
            item { EmptyChip(text = "No playlists offline") }
        } else {
            items(playlists, key = { it.playlistId }) { playlist ->
                DownloadedPlaylistCard(
                    playlist = playlist,
                    onRemove = { onRemovePlaylist(playlist.playlistId) }
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            color = Color(0xFFDAF5FF),
            fontWeight = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun EmptyDownloadsState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFF89F7FE),
            modifier = Modifier
                .padding(bottom = 12.dp)
                .height(64.dp)
                .alpha(0.9f)
        )
        Text(
            text = "Vibe anywhere",
            style = MaterialTheme.typography.headlineSmall.copy(color = Color.White)
        )
        Text(
            text = "Download tracks to unlock offline mode.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White.copy(alpha = 0.7f)
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OfflineSongCard(
    song: OfflineSongEntity,
    onRemove: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .combinedClickable(
                onClick = onToggleFavorite,
                onLongClick = onRemove
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LibraryMusic,
                contentDescription = null,
                tint = Color(0xFF90F7EC),
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title.ifBlank { "Unknown track" },
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
                Text(
                    text = "${song.artist} • ${song.album}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.7f)
                    )
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "favorite",
                    tint = if (song.isFavorite) Color(0xFFFFCE4E) else Color.White.copy(alpha = 0.4f)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "delete",
                    tint = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun DownloadedPlaylistCard(
    playlist: DownloadedPlaylistEntity,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.04f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = Color(0xFFFD8EFF),
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            text = playlist.name.ifBlank { "Untitled Playlist" },
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )
                        Text(
                            text = "${playlist.songIds.size} tracks",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "delete playlist",
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
            AnimatedVisibility(
                visible = playlist.description.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = playlist.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.75f)
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            color = Color.White.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Preview
@Composable
private fun DownloadsScreenPreview() {
    val mockSongs = List(3) {
        OfflineSongEntity(
            songId = "song-$it",
            title = "Neon Pulse $it",
            artist = "Aurora Flux",
            album = "Quantum Dreams",
            durationMs = 210_000,
            audioPath = "/storage/emulated/0/Music/song-$it.mp3",
            coverPath = "",
            isFavorite = it % 2 == 0
        )
    }
    val mockPlaylists = List(2) {
        DownloadedPlaylistEntity(
            playlistId = "playlist-$it",
            name = "Night Drive ${Random.nextInt(100)}",
            description = "Synth-heavy ride through neon skylines.",
            songIds = List(5) { "song-$it" }
        )
    }
    com.soundflux.ui.theme.SoundFluxTheme {
        DownloadsScreen(
            songs = mockSongs,
            playlists = mockPlaylists
        )
    }
}

