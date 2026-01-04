package com.soundflux.ui.screens.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.soundflux.ai.playlist.AiPlaylistGenerator
import com.soundflux.ai.playlist.AiPlaylistInsights
import com.soundflux.ai.playlist.ScoredSong
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiPlaylistUiState(
    val isLoading: Boolean = false,
    val songs: List<ScoredSong> = emptyList(),
    val error: String? = null,
    val insights: AiPlaylistInsights = AiPlaylistInsights()
)

class AiPlaylistViewModel(
    private val userId: String,
    private val generator: AiPlaylistGenerator = AiPlaylistGenerator(
        songRepository = ServiceLocator.songRepository,
        favoritesRepository = ServiceLocator.favoritesRepository,
        recentlyPlayedRepository = ServiceLocator.recentlyPlayedRepository
    )
) : ViewModel() {

    private val _state = MutableStateFlow(AiPlaylistUiState(isLoading = true))
    val state = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (userId.isBlank()) {
            _state.value = AiPlaylistUiState(
                isLoading = false,
                error = "No user session available"
            )
            return
        }

        // TEMPORARY: Mock data for testing - remove live data fetching
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            kotlinx.coroutines.delay(800) // Simulate loading
            
            // Mock data
            val mockSongs = listOf(
                com.soundflux.ai.playlist.ScoredSong(
                    song = com.soundflux.data.model.Song(
                        id = "1",
                        title = "Neon Pulse",
                        artist = "Aurora Flux",
                        genre = "Synthwave",
                        bpm = 128
                    ),
                    score = 0.92,
                    breakdown = com.soundflux.ai.playlist.ScoreBreakdown(0.8, 0.9, 0.95)
                ),
                com.soundflux.ai.playlist.ScoredSong(
                    song = com.soundflux.data.model.Song(
                        id = "2",
                        title = "Chromatic Drift",
                        artist = "Hydra Bloom",
                        genre = "Chill",
                        bpm = 110
                    ),
                    score = 0.87,
                    breakdown = com.soundflux.ai.playlist.ScoreBreakdown(0.7, 0.85, 0.9)
                ),
                com.soundflux.ai.playlist.ScoredSong(
                    song = com.soundflux.data.model.Song(
                        id = "3",
                        title = "Voltage Bloom",
                        artist = "Kaze",
                        genre = "Bass",
                        bpm = 140
                    ),
                    score = 0.85,
                    breakdown = com.soundflux.ai.playlist.ScoreBreakdown(0.75, 0.8, 0.9)
                )
            )
            
            _state.value = AiPlaylistUiState(
                isLoading = false,
                songs = mockSongs,
                insights = AiPlaylistInsights(
                    topGenres = listOf(
                        com.soundflux.ai.playlist.GenreAffinity("Synthwave", 0.45),
                        com.soundflux.ai.playlist.GenreAffinity("Chill", 0.35),
                        com.soundflux.ai.playlist.GenreAffinity("Bass", 0.20)
                    ),
                    averageBpm = 126,
                    recentSample = 12
                )
            )
            
            /* ORIGINAL LIVE DATA CODE - COMMENTED FOR TESTING
            generator.generatePlaylist(userId)
                .onSuccess { result ->
                    _state.value = AiPlaylistUiState(
                        isLoading = false,
                        songs = result.songs,
                        insights = result.insights
                    )
                }
                .onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "Unable to build playlist"
                        )
                    }
                }
            */
        }
    }

    companion object {
        fun factory(userId: String): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AiPlaylistViewModel::class.java)) {
                    return AiPlaylistViewModel(userId) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}

