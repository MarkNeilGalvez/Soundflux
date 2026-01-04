package com.soundflux.data.model

data class MediaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val durationMs: Int,
    val audioUrl: String = "",
    val artworkResId: Int,
    val accentColors: List<Long> = emptyList(),
    val tags: List<String> = emptyList(),
    val isNewRelease: Boolean = false
)

data class MediaCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val trackIds: List<String>,
    val gradient: List<Long>
)


