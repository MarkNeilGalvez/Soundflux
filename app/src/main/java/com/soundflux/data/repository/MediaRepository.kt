package com.soundflux.data.repository

import android.content.Context
import com.soundflux.R
import com.soundflux.analytics.AnalyticsManager
import com.soundflux.data.model.MediaCollection
import com.soundflux.data.model.MediaTrack
import com.soundflux.data.room.FavoriteSongDao
import com.soundflux.data.room.FavoriteSongEntity
import com.soundflux.data.room.MediaCollectionDao
import com.soundflux.data.room.MediaCollectionEntity
import com.soundflux.data.room.MediaTrackDao
import com.soundflux.data.room.MediaTrackEntity
import com.soundflux.data.room.RecentPlayDao
import com.soundflux.data.room.RecentPlayEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MediaRepository(
    private val context: Context,
    private val mediaTrackDao: MediaTrackDao,
    private val mediaCollectionDao: MediaCollectionDao,
    private val favoriteSongDao: FavoriteSongDao,
    private val recentPlayDao: RecentPlayDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    val tracks: StateFlow<List<MediaTrack>> = mediaTrackDao.observeTracks()
        .map { entities -> entities.map { it.toDomain(context) } }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val collections: StateFlow<List<MediaCollection>> = mediaCollectionDao.observeCollections()
        .map { entities -> entities.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        scope.launch { seedCatalogIfNeeded() }
    }

    fun homeFeed(): Flow<HomeFeedData> = combine(collections, tracks) { collections, tracks ->
        val trending = tracks.filter { it.tags.contains("trending") }.take(5)
        val newReleases = tracks.filter { it.isNewRelease }.take(5)
        val personal = tracks.filter { it.tags.contains("personal") }.take(4)
        HomeFeedData(
            featuredPlaylists = collections,
            trendingSongs = trending,
            newReleases = newReleases,
            personalMixes = personal,
            allSongs = tracks
        )
    }

    fun favorites(userId: String): Flow<List<MediaTrack>> = combine(
        tracks,
        favoriteSongDao.observeFavorites(userId)
    ) { trackList, favorites ->
        val trackMap = trackList.associateBy { it.id }
        favorites.mapNotNull { trackMap[it.songId] }
    }

    fun recentlyPlayed(userId: String): Flow<List<MediaTrack>> = combine(
        tracks,
        recentPlayDao.observeRecent(userId)
    ) { trackList, recentEntries ->
        val trackMap = trackList.associateBy { it.id }
        recentEntries.mapNotNull { trackMap[it.songId] }
    }

    suspend fun toggleFavorite(userId: String, trackId: String) {
        withContext(ioDispatcher) {
            val wasFavorite = favoriteSongDao.isFavorite(userId, trackId)
            val track = tracks.value.firstOrNull { it.id == trackId }
            
            if (wasFavorite) {
                favoriteSongDao.delete(userId, trackId)
                // Track unlike event
                AnalyticsManager.trackUnlike(trackId, track?.title)
            } else {
                favoriteSongDao.upsert(
                    FavoriteSongEntity(
                        userId = userId,
                        songId = trackId,
                        addedAt = System.currentTimeMillis()
                    )
                )
                // Track like event
                AnalyticsManager.trackLike(trackId, track?.title)
            }
        }
    }

    suspend fun recordRecent(userId: String, trackId: String) {
        withContext(ioDispatcher) {
            recentPlayDao.upsert(
                RecentPlayEntity(
                    userId = userId,
                    songId = trackId,
                    playedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun seedCatalogIfNeeded() = withContext(ioDispatcher) {
        val seedText = context.resources.openRawResource(R.raw.media_catalog)
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(seedText)
        val trackEntities = root.getJSONArray("tracks").toMediaTrackEntities()
        val collectionEntities = root.getJSONArray("collections").toMediaCollectionEntities()

        val existingTrackIds = mediaTrackDao.getTrackIds().toSet()
        val tracksToInsert =
            if (existingTrackIds.isEmpty()) trackEntities
            else trackEntities.filterNot { it.id in existingTrackIds }

        if (tracksToInsert.isNotEmpty()) {
            mediaTrackDao.insertAll(tracksToInsert)
        }

        val existingCollectionIds = mediaCollectionDao.getCollectionIds().toSet()
        val collectionsToInsert =
            if (existingCollectionIds.isEmpty()) collectionEntities
            else collectionEntities.filterNot { it.id in existingCollectionIds }

        if (collectionsToInsert.isNotEmpty()) {
            mediaCollectionDao.insertAll(collectionsToInsert)
        }
    }

    data class HomeFeedData(
        val featuredPlaylists: List<MediaCollection> = emptyList(),
        val trendingSongs: List<MediaTrack> = emptyList(),
        val newReleases: List<MediaTrack> = emptyList(),
        val personalMixes: List<MediaTrack> = emptyList(),
        val allSongs: List<MediaTrack> = emptyList()
    )

    private fun JSONArray.toMediaTrackEntities(): List<MediaTrackEntity> =
        (0 until length()).map { index ->
            val obj = getJSONObject(index)
            MediaTrackEntity(
                id = obj.getString("id"),
                title = obj.getString("title"),
                artist = obj.getString("artist"),
                album = obj.getString("album"),
                genre = obj.getString("genre"),
                durationMs = obj.getInt("durationMs"),
                audioUrl = obj.optString("audioUrl"),
                artworkRes = obj.optString("artworkRes", "ic_launcher_foreground"),
                accentColors = obj.getJSONArray("accentColors").toColorList(),
                tags = obj.getJSONArray("tags").toStringList(),
                isNewRelease = obj.optBoolean("isNewRelease", false)
            )
        }

    private fun JSONArray.toMediaCollectionEntities(): List<MediaCollectionEntity> =
        (0 until length()).map { index ->
            val obj = getJSONObject(index)
            MediaCollectionEntity(
                id = obj.getString("id"),
                title = obj.getString("title"),
                subtitle = obj.getString("subtitle"),
                trackIds = obj.getJSONArray("trackIds").toStringList(),
                gradient = obj.getJSONArray("gradient").toColorList()
            )
        }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { index -> getString(index) }

    private fun JSONArray.toColorList(): List<Long> =
        (0 until length()).mapNotNull { index ->
            val token = getString(index)
            token.removePrefix("#").removePrefix("0x")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { it.toLong(16) }.getOrNull() }
        }

    private fun MediaTrackEntity.toDomain(context: Context): MediaTrack {
        val artworkId = context.resources.getIdentifier(artworkRes, "drawable", context.packageName)
            .takeIf { it != 0 } ?: R.drawable.ic_launcher_foreground
        return MediaTrack(
            id = id,
            title = title,
            artist = artist,
            album = album,
            genre = genre,
            durationMs = durationMs,
            audioUrl = audioUrl,
            artworkResId = artworkId,
            accentColors = accentColors,
            tags = tags,
            isNewRelease = isNewRelease
        )
    }

    private fun MediaCollectionEntity.toDomain(): MediaCollection =
        MediaCollection(
            id = id,
            title = title,
            subtitle = subtitle,
            trackIds = trackIds,
            gradient = gradient
        )
}
