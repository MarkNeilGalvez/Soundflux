package com.soundflux.util

import android.content.Context
import com.soundflux.data.datastore.UserPreferencesRepository
import com.soundflux.data.repository.AuthRepository
import com.soundflux.data.repository.FavoritesRepository
import com.soundflux.data.repository.MediaRepository
import com.soundflux.data.repository.OfflineCacheRepository
import com.soundflux.data.repository.PlaylistRepository
import com.soundflux.data.repository.RecentlyPlayedRepository
import com.soundflux.data.repository.SongRepository
import com.soundflux.data.repository.StorageRepository
import com.soundflux.data.room.SoundFluxDatabase

object ServiceLocator {

    private var initialized = false
    private lateinit var appContext: Context

    val database: SoundFluxDatabase by lazy {
        ensureInitialized()
        SoundFluxDatabase.getInstance(appContext)
    }

    val offlineCacheRepository: OfflineCacheRepository by lazy {
        OfflineCacheRepository(
            offlineSongDao = database.offlineSongDao(),
            downloadedPlaylistDao = database.downloadedPlaylistDao()
        )
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository()
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        ensureInitialized()
        UserPreferencesRepository(appContext)
    }

    val songRepository: SongRepository by lazy {
        SongRepository()
    }

    val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepository()
    }

    val recentlyPlayedRepository: RecentlyPlayedRepository by lazy {
        RecentlyPlayedRepository()
    }

    val playlistRepository: PlaylistRepository by lazy {
        PlaylistRepository(database.cachedPlaylistDao())
    }

    val mediaRepository: MediaRepository by lazy {
        ensureInitialized()
        MediaRepository(
            context = appContext,
            mediaTrackDao = database.mediaTrackDao(),
            mediaCollectionDao = database.mediaCollectionDao(),
            favoriteSongDao = database.favoriteSongDao(),
            recentPlayDao = database.recentPlayDao()
        )
    }

    val storageRepository: StorageRepository by lazy {
        StorageRepository()
    }

    fun initialize(context: Context) {
        if (!initialized) {
            appContext = context.applicationContext
            initialized = true
        }
    }

    fun currentUserIdOrGuest(): String =
        authRepository.currentUserId ?: LOCAL_GUEST_ID

    fun isGuest(userId: String): Boolean = userId == LOCAL_GUEST_ID

    fun getContext(): Context {
        ensureInitialized()
        return appContext
    }

    private fun ensureInitialized() {
        check(initialized) {
            "ServiceLocator.initialize(context) must be called before accessing dependencies."
        }
    }

    private const val LOCAL_GUEST_ID = "soundflux-guest"
}

