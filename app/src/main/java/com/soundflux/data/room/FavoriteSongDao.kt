package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteSongDao {

    @Query("SELECT * FROM favorite_songs WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeFavorites(userId: String): Flow<List<FavoriteSongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteSongEntity)

    @Query("DELETE FROM favorite_songs WHERE userId = :userId AND songId = :songId")
    suspend fun delete(userId: String, songId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_songs WHERE userId = :userId AND songId = :songId)")
    suspend fun isFavorite(userId: String, songId: String): Boolean
}



