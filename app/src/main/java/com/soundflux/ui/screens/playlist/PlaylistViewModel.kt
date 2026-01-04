package com.soundflux.ui.screens.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.soundflux.analytics.AnalyticsManager
import com.soundflux.data.model.Playlist
import com.soundflux.data.repository.PlaylistRepository
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PlaylistUiState(
    val playlists: List<Playlist> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showCreateDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val editingPlaylist: Playlist? = null,
    val showAddSongDialog: Boolean = false,
    val playlistForSong: Playlist? = null,
    val isAddingSong: Boolean = false
)

class PlaylistViewModel(
    private val userId: String,
    private val playlistRepository: PlaylistRepository = ServiceLocator.playlistRepository
) : ViewModel() {

    private val localPlaylists = mutableListOf<Playlist>()
    private val _state = MutableStateFlow(PlaylistUiState(isLoading = true))
    val state = _state.asStateFlow()

    init {
        playlistRepository.observeCachedPlaylists(userId)?.let { flow ->
            viewModelScope.launch {
                flow.collectLatest { cached ->
                    localPlaylists.clear()
                    localPlaylists.addAll(cached)
                    _state.update { it.copy(playlists = cached, isLoading = false) }
                }
            }
        }
        loadPlaylists()
    }

    fun loadPlaylists() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            playlistRepository.getPlaylistsForUser(userId)
                .onSuccess { playlists ->
                    localPlaylists.clear()
                    localPlaylists.addAll(playlists)
                    _state.update { it.copy(playlists = playlists, isLoading = false) }
                    playlistRepository.cachePlaylists(userId, playlists)
                }
                .onFailure { error ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            playlists = localPlaylists.toList(),
                            error = error.message ?: "Failed to load playlists"
                        ) 
                    }
                }
        }
    }

    fun showCreateDialog() {
        _state.update { it.copy(showCreateDialog = true) }
    }

    fun hideCreateDialog() {
        _state.update { it.copy(showCreateDialog = false) }
    }

    fun showEditDialog(playlist: Playlist) {
        _state.update { 
            it.copy(
                showEditDialog = true, 
                editingPlaylist = playlist
            ) 
        }
    }

    fun hideEditDialog() {
        _state.update { 
            it.copy(
                showEditDialog = false, 
                editingPlaylist = null
            ) 
        }
    }

    fun showAddSongDialog(playlist: Playlist) {
        _state.update {
            it.copy(
                showAddSongDialog = true,
                playlistForSong = playlist
            )
        }
    }

    fun hideAddSongDialog() {
        _state.update {
            it.copy(
                showAddSongDialog = false,
                playlistForSong = null,
                isAddingSong = false
            )
        }
    }

    fun createPlaylist(name: String, description: String, isPublic: Boolean = true) {
        if (name.isBlank()) {
            _state.update { it.copy(error = "Playlist name cannot be empty") }
            return
        }

        viewModelScope.launch {
            val playlist = Playlist(
                id = UUID.randomUUID().toString(),
                ownerId = userId,
                name = name.trim(),
                description = description.trim(),
                isPublic = isPublic,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )

            localPlaylists.add(0, playlist)
            _state.update { 
                it.copy(
                    playlists = localPlaylists.toList(),
                    showCreateDialog = false,
                    error = null
                ) 
            }
            playlistRepository.cachePlaylists(userId, localPlaylists)

            playlistRepository.createPlaylist(playlist)
                .onSuccess {
                    // Track playlist creation
                    AnalyticsManager.trackPlaylistCreated(
                        playlistId = playlist.id,
                        playlistName = playlist.name,
                        isPublic = playlist.isPublic
                    )
                    loadPlaylists()
                }
                .onFailure { error ->
                    _state.update { 
                        it.copy(
                            error = error.message ?: "Failed to create playlist"
                        ) 
                    }
                }
        }
    }

    fun updatePlaylist(playlist: Playlist, name: String, description: String, isPublic: Boolean) {
        if (name.isBlank()) {
            _state.update { it.copy(error = "Playlist name cannot be empty") }
            return
        }

        viewModelScope.launch {
            val updatedPlaylist = playlist.copy(
                name = name.trim(),
                description = description.trim(),
                isPublic = isPublic,
                updatedAt = Timestamp.now()
            )

            val index = localPlaylists.indexOfFirst { it.id == playlist.id }
            val previous = if (index != -1) localPlaylists[index] else null
            if (index != -1) {
                localPlaylists[index] = updatedPlaylist
                _state.update { it.copy(playlists = localPlaylists.toList()) }
                playlistRepository.cachePlaylists(userId, localPlaylists)
            }

            playlistRepository.updatePlaylist(updatedPlaylist)
                .onSuccess {
                    // Track playlist update
                    AnalyticsManager.trackPlaylistUpdated(
                        playlistId = updatedPlaylist.id,
                        playlistName = updatedPlaylist.name
                    )
                    _state.update { 
                        it.copy(
                            showEditDialog = false,
                            editingPlaylist = null,
                            error = null
                        ) 
                    }
                    loadPlaylists()
                }
                .onFailure { error ->
                    if (index != -1 && previous != null) {
                        localPlaylists[index] = previous
                        _state.update { it.copy(playlists = localPlaylists.toList()) }
                    }
                    _state.update { 
                        it.copy(
                            error = error.message ?: "Failed to update playlist"
                        ) 
                    }
                }
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            val index = localPlaylists.indexOfFirst { it.id == playlistId }
            val removed = if (index != -1) localPlaylists.removeAt(index) else null
            if (removed != null) {
                _state.update { it.copy(playlists = localPlaylists.toList()) }
                playlistRepository.cachePlaylists(userId, localPlaylists)
            }

            playlistRepository.deletePlaylist(playlistId)
                .onSuccess { 
                    // Track playlist deletion
                    AnalyticsManager.trackPlaylistDeleted(playlistId)
                    loadPlaylists() 
                }
                .onFailure { error ->
                    if (removed != null) {
                        localPlaylists.add(index, removed)
                        _state.update { it.copy(playlists = localPlaylists.toList()) }
                    }
                    _state.update { 
                        it.copy(
                            error = error.message ?: "Failed to delete playlist"
                        ) 
                    }
                }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun addSongToPlaylist(songId: String) {
        val playlist = _state.value.playlistForSong ?: run {
            _state.update { it.copy(error = "No playlist selected") }
            return
        }

        val trimmed = songId.trim()
        if (trimmed.isEmpty()) {
            _state.update { it.copy(error = "Enter a song ID") }
            return
        }
        // Prevent duplicates locally
        if (playlist.songIds.contains(trimmed)) {
            _state.update { it.copy(error = "Song already in playlist") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isAddingSong = true, error = null) }
            playlistRepository.addSongToPlaylist(playlist.id, trimmed)
                .onSuccess {
                    // Track song added to playlist
                    AnalyticsManager.trackSongAddedToPlaylist(
                        playlistId = playlist.id,
                        songId = trimmed,
                        playlistName = playlist.name
                    )
                    hideAddSongDialog()
                    loadPlaylists()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isAddingSong = false,
                            error = error.message ?: "Failed to add song"
                        )
                    }
                }
        }
    }
}

@Suppress("UNCHECKED_CAST")
class PlaylistViewModelFactory(
    private val userId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PlaylistViewModel(userId) as T
    }
}

