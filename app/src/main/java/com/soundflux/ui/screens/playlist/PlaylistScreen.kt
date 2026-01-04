package com.soundflux.ui.screens.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soundflux.data.model.Playlist
import com.soundflux.ui.components.CenteredButtonText
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.components.ScreenTopBar
import com.soundflux.ui.components.TopBarAction
import com.soundflux.ui.theme.SoundFluxThemeExtras
import com.soundflux.util.ServiceLocator

@Composable
fun PlaylistRoute(
    userId: String = ServiceLocator.currentUserIdOrGuest(),
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: PlaylistViewModel = viewModel(
        factory = PlaylistViewModelFactory(userId)
    )
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(SoundFluxThemeExtras.neon.backgroundGradient))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(paddingValues)
        ) {
            ScreenTopBar(
                title = "Playlists",
                navigationIcon = Icons.Rounded.Menu,
                onNavigationClick = onOpenDrawer,
                actions = listOf(
                    TopBarAction(
                        icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = "Create playlist",
                        onClick = { viewModel.showCreateDialog() }
                    )
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.isLoading) {
                    Text(
                        text = "Loading playlists...",
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(16.dp)
                    )
                } else if (state.playlists.isEmpty()) {
                    Text(
                        text = "No playlists yet. Create one to get started!",
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(16.dp)
                    )
                }

                NeonButton(
                    text = "Create playlist",
                    icon = {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null, tint = Color.White)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    viewModel.showCreateDialog()
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.playlists, key = { it.id }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onEdit = { viewModel.showEditDialog(playlist) },
                            onDelete = { viewModel.deletePlaylist(playlist.id) },
                    onAddSong = { viewModel.showAddSongDialog(playlist) }
                        )
                    }
                }
            }
        }
    }

    // Create Dialog
    if (state.showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { viewModel.hideCreateDialog() },
            onConfirm = { name, description, isPublic ->
                viewModel.createPlaylist(name, description, isPublic)
            }
        )
    }

    // Edit Dialog
    state.editingPlaylist?.let { playlist ->
        if (state.showEditDialog) {
            EditPlaylistDialog(
                playlist = playlist,
                onDismiss = { viewModel.hideEditDialog() },
                onConfirm = { name, description, isPublic ->
                    viewModel.updatePlaylist(playlist, name, description, isPublic)
                }
            )
        }

    if (state.showAddSongDialog) {
        AddSongDialog(
            playlistName = state.playlistForSong?.name.orEmpty(),
            isSubmitting = state.isAddingSong,
            onDismiss = { viewModel.hideAddSongDialog() },
            onConfirm = { songId ->
                viewModel.addSongToPlaylist(songId)
            }
        )
    }
    }
}

@Composable
private fun PlaylistCard(
    playlist: Playlist,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddSong: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 28.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White, 
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "${playlist.songIds.size} songs • ${playlist.description.ifEmpty { "No description" }}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.75f))
                    )
                    if (playlist.isPublic) {
                        Text(
                            text = "Public",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f))
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Rounded.Edit, contentDescription = "edit", tint = Color.White)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Rounded.Delete, contentDescription = "delete", tint = Color.White.copy(alpha = 0.7f))
                    }
                }
            }
            NeonButton(
                text = "Add songs",
                icon = {
                    Icon(imageVector = Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                onAddSong()
            }
        }
    }
}

@Composable
private fun AddSongDialog(
    playlistName: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var songId by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add song to $playlistName", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter a Song ID to add it to this playlist.",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = songId,
                    onValueChange = { songId = it },
                    label = { Text("Song ID", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(songId) },
                enabled = songId.isNotBlank() && !isSubmitting
            ) {
                CenteredButtonText(
                    text = if (isSubmitting) "Adding…" else "Add",
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                CenteredButtonText(
                    text = "Cancel",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        },
        containerColor = SoundFluxThemeExtras.neon.backgroundGradient.first(),
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(true) }
    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.08f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Playlist", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name", color = Color.White.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)", color = Color.White.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = fieldColors
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it }
                    )
                    Text("Make playlist public", color = Color.White)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, description, isPublic)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                CenteredButtonText(text = "Create", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                CenteredButtonText(
                    text = "Cancel",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        },
        containerColor = SoundFluxThemeExtras.neon.backgroundGradient.first(),
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
}

@Composable
private fun EditPlaylistDialog(
    playlist: Playlist,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(playlist.name) }
    var description by remember { mutableStateOf(playlist.description) }
    var isPublic by remember { mutableStateOf(playlist.isPublic) }
    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.08f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color.White,
        unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Playlist", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name", color = Color.White.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)", color = Color.White.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = fieldColors
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it }
                    )
                    Text("Make playlist public", color = Color.White)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, description, isPublic)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                CenteredButtonText(text = "Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                CenteredButtonText(
                    text = "Cancel",
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        },
        containerColor = SoundFluxThemeExtras.neon.backgroundGradient.first(),
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
}
