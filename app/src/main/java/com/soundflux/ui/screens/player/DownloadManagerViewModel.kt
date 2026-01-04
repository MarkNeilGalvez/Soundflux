package com.soundflux.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.soundflux.data.repository.OfflineCacheRepository
import com.soundflux.data.room.DownloadedPlaylistEntity
import com.soundflux.data.room.OfflineSongEntity
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DownloadManagerViewModel(
    private val userId: String,
    private val repository: OfflineCacheRepository
) : ViewModel() {

    // TEMPORARY: Mock data for testing - remove live data fetching
    val offlineSongs: StateFlow<List<OfflineSongEntity>> = 
        kotlinx.coroutines.flow.MutableStateFlow<List<OfflineSongEntity>>(emptyList())
            .asStateFlow()
    
    val downloadedPlaylists: StateFlow<List<DownloadedPlaylistEntity>> = 
        kotlinx.coroutines.flow.MutableStateFlow<List<DownloadedPlaylistEntity>>(emptyList())
            .asStateFlow()
    
    /* ORIGINAL LIVE DATA CODE - COMMENTED FOR TESTING
    val offlineSongs: StateFlow<List<OfflineSongEntity>> =
        repository.observeOfflineSongs(userId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val downloadedPlaylists: StateFlow<List<DownloadedPlaylistEntity>> =
        repository.observeDownloadedPlaylists(userId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    */

    fun deleteOfflineSong(songId: String) {
        viewModelScope.launch {
            repository.deleteOfflineSong(songId)
        }
    }

    fun toggleFavorite(entity: OfflineSongEntity) {
        viewModelScope.launch {
            repository.saveOfflineSong(entity.copy(isFavorite = !entity.isFavorite))
        }
    }

    fun updateLyrics(songId: String, lyrics: String?) {
        viewModelScope.launch {
            repository.updateLyrics(songId, lyrics)
        }
    }

    fun deleteDownloadedPlaylist(playlistId: String) {
        viewModelScope.launch {
            repository.deleteDownloadedPlaylist(playlistId)
        }
    }

    companion object {
        fun provideFactory(userId: String) = viewModelFactory {
            initializer {
                DownloadManagerViewModel(
                    userId = userId,
                    repository = ServiceLocator.offlineCacheRepository
                )
            }
        }
    }
}

