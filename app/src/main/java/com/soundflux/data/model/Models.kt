package com.soundflux.data.model

import com.google.firebase.Timestamp

data class User(
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val followerCount: Int = 0,
    val playlistCount: Int = 0,
    val uploadsCount: Int = 0
)

data class Playlist(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val isPublic: Boolean = true,
    val songIds: List<String> = emptyList(),
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

data class Song(
    val id: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val durationMs: Long = 0L,
    val audioUrl: String = "",
    val coverUrl: String = "",
    val uploaderId: String = "",
    val genre: String = "",
    val mood: String = "",
    val bpm: Int = 120,
    val isDownloadable: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
)

data class Favorite(
    val userId: String = "",
    val songId: String = "",
    val addedAt: Timestamp = Timestamp.now()
)

data class RecentlyPlayed(
    val userId: String = "",
    val songId: String = "",
    val playedAt: Timestamp = Timestamp.now()
)

data class UserSettings(
    val userId: String = "",
    val colorTheme: String = "NeonPulse",
    val equalizerPreset: String = "Balanced",
    val vibeModeEnabled: Boolean = false,
    val lastUpdated: Timestamp = Timestamp.now()
)

