package com.soundflux.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_songs")
data class OfflineSongEntity(
    @PrimaryKey val songId: String,
    val userId: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val durationMs: Long = 0L,
    val audioPath: String = "",
    val coverPath: String = "",
    val lyrics: String? = null,
    val bitrateKbps: Int = 320,
    val fileSizeBytes: Long = 0L,
    val downloadedAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

