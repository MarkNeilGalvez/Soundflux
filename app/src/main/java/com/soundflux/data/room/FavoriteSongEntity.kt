package com.soundflux.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorite_songs",
    primaryKeys = ["userId", "songId"]
)
data class FavoriteSongEntity(
    val userId: String,
    val songId: String,
    val addedAt: Long
)



