package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedPlaylistDao {

    @Query("SELECT * FROM cached_playlists WHERE ownerId = :ownerId ORDER BY updatedAt DESC")
    fun observePlaylists(ownerId: String): Flow<List<CachedPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(playlists: List<CachedPlaylistEntity>)

    @Query("DELETE FROM cached_playlists WHERE ownerId = :ownerId")
    suspend fun clearForUser(ownerId: String)
}


