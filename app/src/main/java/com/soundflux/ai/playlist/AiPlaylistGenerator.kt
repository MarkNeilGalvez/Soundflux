package com.soundflux.ai.playlist

import com.soundflux.data.model.Favorite
import com.soundflux.data.model.RecentlyPlayed
import com.soundflux.data.model.Song
import com.soundflux.data.repository.FavoritesRepository
import com.soundflux.data.repository.RecentlyPlayedRepository
import com.soundflux.data.repository.SongRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.abs
import kotlin.math.roundToInt

class AiPlaylistGenerator(
    private val songRepository: SongRepository,
    private val favoritesRepository: FavoritesRepository,
    private val recentlyPlayedRepository: RecentlyPlayedRepository
) {

    suspend fun generatePlaylist(
        userId: String,
        targetSize: Int = DEFAULT_PLAYLIST_SIZE
    ): Result<AiPlaylistResult> = runCatching {
        require(userId.isNotBlank()) { "User id is required" }

        coroutineScope {
            val songsDeferred = async { songRepository.getSongs(limit = SONG_POOL_LIMIT).getOrThrow() }
            val favoritesDeferred = async { favoritesRepository.getFavoritesForUser(userId).getOrThrow() }
            val recentDeferred = async { recentlyPlayedRepository.getRecentForUser(userId, RECENT_SAMPLE_LIMIT).getOrThrow() }

            val songs = songsDeferred.await()
            val favorites = favoritesDeferred.await()
            val recent = recentDeferred.await()

            val songIndex = songs.associateBy { it.id }.toMutableMap()
            ensureSongsLoaded(songIndex, favorites, recent)

            val genreWeights = buildGenreWeights(favorites, songIndex)
            val averageBpm = computeAverageBpm(favorites, recent, songIndex)
            val playCounts = recent.groupingBy { it.songId }.eachCount()
            val maxPlayCount = playCounts.values.maxOrNull()?.takeIf { it > 0 } ?: 1

            val scoredSongs = songIndex.values
                .asSequence()
                .filter { it.id.isNotBlank() }
                .map { song ->
                    val historyScore = ((playCounts[song.id] ?: 0).toDouble() / maxPlayCount).coerceIn(0.0, 1.0)
                    val genreScore = genreWeights[song.genre] ?: 0.0
                    val bpmScore = scoreBpm(song.bpm, averageBpm)
                    val finalScore = historyScore * HISTORY_WEIGHT +
                        genreScore * GENRE_WEIGHT +
                        bpmScore * BPM_WEIGHT

                    ScoredSong(
                        song = song,
                        score = finalScore,
                        breakdown = ScoreBreakdown(
                            history = historyScore,
                            genre = genreScore,
                            bpm = bpmScore
                        )
                    )
                }
                .sortedByDescending { it.score }
                .take(targetSize)
                .toList()

            AiPlaylistResult(
                songs = scoredSongs,
                insights = AiPlaylistInsights(
                    topGenres = genreWeights.entries
                        .sortedByDescending { it.value }
                        .take(MAX_TOP_GENRES)
                        .map { GenreAffinity(it.key, it.value) },
                    averageBpm = averageBpm.roundToInt(),
                    recentSample = recent.size
                )
            )
        }
    }

    private suspend fun ensureSongsLoaded(
        songIndex: MutableMap<String, Song>,
        favorites: List<Favorite>,
        recent: List<RecentlyPlayed>
    ) {
        val ids = buildSet {
            favorites.mapTo(this) { it.songId }
            recent.mapTo(this) { it.songId }
        }
        val missing = ids.filter { it.isNotBlank() && !songIndex.containsKey(it) }
        if (missing.isEmpty()) return
        for (songId in missing) {
            val resolved = songRepository.getSong(songId).getOrNull()
            if (resolved != null) {
                songIndex[songId] = resolved
            }
        }
    }

    private fun buildGenreWeights(
        favorites: List<Favorite>,
        songs: Map<String, Song>
    ): Map<String, Double> {
        val counts = favorites
            .mapNotNull { favorite -> songs[favorite.songId]?.genre?.takeIf { it.isNotBlank() } }
            .groupingBy { it }
            .eachCount()
        val total = counts.values.sum().takeIf { it > 0 } ?: return emptyMap()
        return counts.mapValues { it.value.toDouble() / total }
    }

    private fun computeAverageBpm(
        favorites: List<Favorite>,
        recent: List<RecentlyPlayed>,
        songs: Map<String, Song>
    ): Double {
        val favoriteBpms = favorites.mapNotNull { songs[it.songId]?.bpm?.takeIf { bpm -> bpm > 0 } }
        val recentBpms = recent.mapNotNull { songs[it.songId]?.bpm?.takeIf { bpm -> bpm > 0 } }
        val pool = when {
            favoriteBpms.isNotEmpty() -> favoriteBpms
            recentBpms.isNotEmpty() -> recentBpms
            else -> songs.values.mapNotNull { it.bpm.takeIf { bpm -> bpm > 0 } }
        }
        return pool.average().takeIf { !it.isNaN() } ?: DEFAULT_BPM.toDouble()
    }

    private fun scoreBpm(songBpm: Int, targetBpm: Double): Double {
        if (songBpm <= 0) return 0.5
        val diff = abs(songBpm - targetBpm)
        val normalized = 1 - (diff / BPM_TOLERANCE)
        return normalized.coerceIn(0.0, 1.0)
    }

    companion object {
        private const val DEFAULT_PLAYLIST_SIZE = 20
        private const val SONG_POOL_LIMIT = 500L
        private const val RECENT_SAMPLE_LIMIT = 200L
        private const val DEFAULT_BPM = 120
        private const val HISTORY_WEIGHT = 0.5
        private const val GENRE_WEIGHT = 0.3
        private const val BPM_WEIGHT = 0.2
        private const val BPM_TOLERANCE = 80.0
        private const val MAX_TOP_GENRES = 3
    }
}

data class AiPlaylistResult(
    val songs: List<ScoredSong>,
    val insights: AiPlaylistInsights
)

data class ScoredSong(
    val song: Song,
    val score: Double,
    val breakdown: ScoreBreakdown
)

data class ScoreBreakdown(
    val history: Double,
    val genre: Double,
    val bpm: Double
)

data class AiPlaylistInsights(
    val topGenres: List<GenreAffinity> = emptyList(),
    val averageBpm: Int = 120,
    val recentSample: Int = 0
)

data class GenreAffinity(
    val genre: String,
    val weight: Double
)

