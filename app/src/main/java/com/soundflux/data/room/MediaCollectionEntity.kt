package com.soundflux.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_collections")
data class MediaCollectionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val trackIds: List<String>,
    val gradient: List<Long>
)



