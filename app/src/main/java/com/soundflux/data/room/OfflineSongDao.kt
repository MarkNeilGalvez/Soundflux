package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineSongDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSong(song: OfflineSongEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongs(songs: List<OfflineSongEntity>)

    @Query("SELECT * FROM offline_songs WHERE userId = :userId ORDER BY downloadedAt DESC")
    fun observeSongs(userId: String): Flow<List<OfflineSongEntity>>

    @Query("SELECT * FROM offline_songs WHERE songId = :songId LIMIT 1")
    suspend fun getSong(songId: String): OfflineSongEntity?

    @Query("UPDATE offline_songs SET lyrics = :lyrics WHERE songId = :songId")
    suspend fun updateLyrics(songId: String, lyrics: String?)

    @Query("DELETE FROM offline_songs WHERE songId = :songId")
    suspend fun deleteSong(songId: String)

    @Query("DELETE FROM offline_songs WHERE userId = :userId")
    suspend fun clearUserSongs(userId: String)
}

