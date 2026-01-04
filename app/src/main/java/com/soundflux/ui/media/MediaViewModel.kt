package com.soundflux.ui.media

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.soundflux.R
import com.soundflux.analytics.AnalyticsManager
import com.soundflux.data.model.MediaCollection
import com.soundflux.data.model.MediaTrack
import com.soundflux.data.repository.MediaRepository
import com.soundflux.player.PlaybackState
import com.soundflux.player.SharedPlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MediaViewModel(
    private val userId: String,
    private val repository: MediaRepository,
    private val isGuest: Boolean
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _searchFilter = MutableStateFlow(SearchFilter.ALL)
    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())

    val playbackState: StateFlow<PlaybackState> = SharedPlayerManager.state
    val allSongs: StateFlow<List<MediaTrack>> = repository.tracks

    val homeState: StateFlow<HomeUiState> = repository.homeFeed()
        .map { feed ->
            HomeUiState(
                featured = feed.featuredPlaylists.map { it.toUiCard() },
                personalMixes = feed.personalMixes.map { it.toSongCard() },
                trendingSongs = feed.trendingSongs.map { it.toSongCard() },
                newReleases = feed.newReleases.map { it.toSongCard() },
                allSongs = feed.allSongs.map { it.toSongCard() }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    val favorites: StateFlow<List<MediaTrack>> = repository.favorites(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val libraryState: StateFlow<LibraryUiState> = combine(
        repository.recentlyPlayed(userId),
        repository.tracks
    ) { recent, catalog ->
        val guestPlaylists = if (isGuest) buildGuestPlaylists(catalog) else emptyList()
        val fallbackRecent = if (recent.isNotEmpty()) {
            recent
        } else if (isGuest) {
            catalog.take(6)
        } else {
            emptyList()
        }
        LibraryUiState(
            recentlyPlayed = fallbackRecent,
            guestPlaylists = guestPlaylists,
            isGuest = isGuest
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState(isGuest = isGuest))

    val searchState: StateFlow<SearchUiState> = combine(
        _searchQuery,
        _searchFilter,
        repository.tracks,
        _recentSearches
    ) { query, filter, tracks, recents ->
        val results = if (query.isBlank()) {
            emptyList()
        } else {
            tracks.filter { track ->
                track.title.contains(query, ignoreCase = true) ||
                    track.artist.contains(query, ignoreCase = true) ||
                    track.genre.contains(query, ignoreCase = true)
            }.filter { track ->
                when (filter) {
                    SearchFilter.ALL -> true
                    SearchFilter.MUSIC -> true
                    else -> false
                }
            }
        }
        SearchUiState(
            query = query,
            selectedFilter = filter,
            results = results,
            recentSearches = recents
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun toggleFavorite(trackId: String) {
        if (trackId.isBlank()) return
        viewModelScope.launch {
            repository.toggleFavorite(userId, trackId)
        }
    }

    fun playTrack(context: Context, trackId: String, forcePlay: Boolean = true) {
        if (trackId.isBlank()) return
        val queue = repository.tracks.value
        val track = queue.firstOrNull { it.id == trackId } ?: return
        viewModelScope.launch {
            SharedPlayerManager.playTrack(context, track, queue, forcePlay)
            repository.recordRecent(userId, trackId)
        }
    }

    fun updateSearchQuery(query: String) {
        val previousQuery = _searchQuery.value
        _searchQuery.value = query
        
        // Track search query when user submits a meaningful search (query length >= 2)
        // Only track when query changes from empty/short to meaningful, or when it's a new meaningful query
        if (query.length >= 2 && query != previousQuery) {
            viewModelScope.launch {
                // Wait a bit for search results to be computed
                kotlinx.coroutines.delay(300)
                val resultCount = searchState.value.results.size
                AnalyticsManager.trackSearchQuery(
                    query = query,
                    resultCount = resultCount,
                    filter = searchState.value.selectedFilter.name
                )
            }
        }
    }

    fun clearSearchQuery() {
        _searchQuery.value = ""
    }

    fun updateSearchFilter(filter: SearchFilter) {
        _searchFilter.value = filter
    }

    fun rememberSearch(label: String) {
        if (label.isBlank()) return
        _recentSearches.update { current ->
            (listOf(label) + current.filterNot { it.equals(label, ignoreCase = true) }).take(6)
        }
    }

    fun handleSearchSelection(trackId: String, label: String) {
        rememberSearch(label)
        
        // Track search result selection
        val query = _searchQuery.value
        val results = searchState.value.results
        val position = results.indexOfFirst { it.id == trackId }.takeIf { it >= 0 }
        AnalyticsManager.trackSearchResultSelected(
            trackId = trackId,
            query = query,
            position = position
        )
    }

    companion object {
        fun factory(userId: String, repository: MediaRepository, isGuest: Boolean) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MediaViewModel(userId, repository, isGuest) as T
            }
        }
    }
}

data class HomeUiState(
    val featured: List<HomeHighlight> = emptyList(),
    val personalMixes: List<HomeSongCard> = emptyList(),
    val trendingSongs: List<HomeSongCard> = emptyList(),
    val newReleases: List<HomeSongCard> = emptyList(),
    val allSongs: List<HomeSongCard> = emptyList()
)

data class HomeHighlight(
    val id: String,
    val title: String,
    val subtitle: String,
    val gradient: List<Long>
)

data class HomeSongCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val gradient: List<Long>
)

data class LibraryUiState(
    val recentlyPlayed: List<MediaTrack> = emptyList(),
    val guestPlaylists: List<GuestPlaylistUi> = emptyList(),
    val isGuest: Boolean = false
)

data class SearchUiState(
    val query: String = "",
    val selectedFilter: SearchFilter = SearchFilter.ALL,
    val results: List<MediaTrack> = emptyList(),
    val recentSearches: List<String> = emptyList()
) {
    val filters: List<SearchFilter> = SearchFilter.values().toList()
}

enum class SearchFilter(val label: String) {
    ALL("All"),
    MUSIC("Music"),
    PODCASTS("Podcasts"),
    AUDIOBOOKS("Audiobooks")
}

private fun MediaCollection.toUiCard() = HomeHighlight(
    id = id,
    title = title,
    subtitle = subtitle,
    gradient = gradient
)

private fun MediaTrack.toSongCard() = HomeSongCard(
    id = id,
    title = title,
    subtitle = artist,
    gradient = accentColors.takeIf { it.isNotEmpty() } ?: listOf(0xFF7B2FF7L, 0xFFFF3CACL)
)

data class GuestPlaylistUi(
    val id: String,
    val title: String,
    val description: String,
    val trackCount: Int,
    val coverArtRes: Int,
    val accentColors: List<Long> = emptyList()
)

private fun buildGuestPlaylists(catalog: List<MediaTrack>): List<GuestPlaylistUi> {
    if (catalog.isEmpty()) return emptyList()
    val seeds = listOf(
        "Neon Boost" to "High-energy hits to demo SoundFlux.",
        "Lofi Coding" to "Chill beats to keep you in flow.",
        "Throwback Station" to "90s and 00s nostalgia."
    )
    val chunks = catalog.chunked(6)
    return seeds.mapIndexedNotNull { index, (title, description) ->
        val chunk = chunks.getOrNull(index) ?: return@mapIndexedNotNull null
        val cover = chunk.firstOrNull()?.artworkResId ?: R.drawable.ic_launcher_foreground
        val accent = chunk.firstOrNull()?.accentColors ?: emptyList()
        GuestPlaylistUi(
            id = "guest_playlist_$index",
            title = title,
            description = description,
            trackCount = chunk.size,
            coverArtRes = cover,
            accentColors = accent
        )
    }
}

