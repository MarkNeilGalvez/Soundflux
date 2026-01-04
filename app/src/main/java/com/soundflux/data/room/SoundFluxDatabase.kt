package com.soundflux.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        OfflineSongEntity::class,
        DownloadedPlaylistEntity::class,
        CachedPlaylistEntity::class,
        MediaTrackEntity::class,
        MediaCollectionEntity::class,
        FavoriteSongEntity::class,
        RecentPlayEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class SoundFluxDatabase : RoomDatabase() {

    abstract fun offlineSongDao(): OfflineSongDao
    abstract fun downloadedPlaylistDao(): DownloadedPlaylistDao
    abstract fun cachedPlaylistDao(): CachedPlaylistDao
    abstract fun mediaTrackDao(): MediaTrackDao
    abstract fun mediaCollectionDao(): MediaCollectionDao
    abstract fun favoriteSongDao(): FavoriteSongDao
    abstract fun recentPlayDao(): RecentPlayDao

    companion object {
        @Volatile
        private var instance: SoundFluxDatabase? = null

        fun getInstance(context: Context): SoundFluxDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }

        private fun buildDatabase(context: Context): SoundFluxDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                SoundFluxDatabase::class.java,
                "soundflux.db"
            ).fallbackToDestructiveMigration()
                .build()
    }
}

