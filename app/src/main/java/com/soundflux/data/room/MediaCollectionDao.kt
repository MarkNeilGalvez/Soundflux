package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaCollectionDao {

    @Query("SELECT * FROM media_collections ORDER BY title")
    fun observeCollections(): Flow<List<MediaCollectionEntity>>

    @Query("SELECT COUNT(*) FROM media_collections")
    suspend fun countCollections(): Int

    @Query("SELECT id FROM media_collections")
    suspend fun getCollectionIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(collections: List<MediaCollectionEntity>)
}


