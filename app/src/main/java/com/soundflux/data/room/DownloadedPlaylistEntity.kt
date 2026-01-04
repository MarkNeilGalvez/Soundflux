package com.soundflux.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_playlists")
data class DownloadedPlaylistEntity(
    @PrimaryKey val playlistId: String,
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val coverPath: String = "",
    val songIds: List<String> = emptyList(),
    val downloadedAt: Long = System.currentTimeMillis()
)

