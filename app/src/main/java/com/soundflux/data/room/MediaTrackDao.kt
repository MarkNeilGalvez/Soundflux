package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaTrackDao {

    @Query("SELECT * FROM media_tracks ORDER BY title")
    fun observeTracks(): Flow<List<MediaTrackEntity>>

    @Query("SELECT COUNT(*) FROM media_tracks")
    suspend fun countTracks(): Int

    @Query("SELECT id FROM media_tracks")
    suspend fun getTrackIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<MediaTrackEntity>)
}


