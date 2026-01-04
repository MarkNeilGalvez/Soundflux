package com.soundflux.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_tracks")
data class MediaTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val durationMs: Int,
    val audioUrl: String,
    val artworkRes: String,
    val accentColors: List<Long>,
    val tags: List<String>,
    val isNewRelease: Boolean
)



