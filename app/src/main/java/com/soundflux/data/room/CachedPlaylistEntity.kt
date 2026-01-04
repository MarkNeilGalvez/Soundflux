package com.soundflux.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.soundflux.data.model.Playlist
import java.util.Date

@Entity(tableName = "cached_playlists")
data class CachedPlaylistEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val name: String,
    val description: String,
    val coverUrl: String,
    val isPublic: Boolean,
    val songIds: List<String>,
    val createdAt: Long,
    val updatedAt: Long
)

fun CachedPlaylistEntity.toPlaylist(): Playlist =
    Playlist(
        id = id,
        ownerId = ownerId,
        name = name,
        description = description,
        coverUrl = coverUrl,
        isPublic = isPublic,
        songIds = songIds,
        createdAt = Timestamp(Date(createdAt)),
        updatedAt = Timestamp(Date(updatedAt))
    )

fun Playlist.toCachedEntity(): CachedPlaylistEntity =
    CachedPlaylistEntity(
        id = id,
        ownerId = ownerId,
        name = name,
        description = description,
        coverUrl = coverUrl,
        isPublic = isPublic,
        songIds = songIds,
        createdAt = createdAt.toDate().time,
        updatedAt = updatedAt.toDate().time
    )


