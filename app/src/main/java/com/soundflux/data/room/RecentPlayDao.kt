package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentPlayDao {

    @Query("SELECT * FROM recent_plays WHERE userId = :userId ORDER BY playedAt DESC LIMIT :limit")
    fun observeRecent(userId: String, limit: Int = 10): Flow<List<RecentPlayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentPlayEntity)
}



