package com.soundflux.data.room

import androidx.room.Entity

@Entity(
    tableName = "recent_plays",
    primaryKeys = ["userId", "songId"]
)
data class RecentPlayEntity(
    val userId: String,
    val songId: String,
    val playedAt: Long
)



