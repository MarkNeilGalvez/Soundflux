package com.soundflux.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.analytics.ktx.logEvent
import com.google.firebase.ktx.Firebase

/**
 * Centralized analytics manager for tracking key user interactions.
 * Uses Firebase Analytics to track events that help tune the experience.
 */
object AnalyticsManager {
    private val analytics: FirebaseAnalytics by lazy {
        Firebase.analytics
    }

    /**
     * Track when playback starts for a track
     */
    fun trackPlaybackStart(
        trackId: String,
        trackTitle: String? = null,
        artist: String? = null,
        genre: String? = null
    ) {
        analytics.logEvent("playback_start") {
            param("track_id", trackId)
            trackTitle?.let { param("track_title", it) }
            artist?.let { param("artist", it) }
            genre?.let { param("genre", it) }
        }
    }

    /**
     * Track when a user likes a track
     */
    fun trackLike(trackId: String, trackTitle: String? = null) {
        analytics.logEvent("track_liked") {
            param("track_id", trackId)
            trackTitle?.let { param("track_title", it) }
        }
    }

    /**
     * Track when a user unlikes a track
     */
    fun trackUnlike(trackId: String, trackTitle: String? = null) {
        analytics.logEvent("track_unliked") {
            param("track_id", trackId)
            trackTitle?.let { param("track_title", it) }
        }
    }

    /**
     * Track search queries performed by users
     */
    fun trackSearchQuery(
        query: String,
        resultCount: Int? = null,
        filter: String? = null
    ) {
        analytics.logEvent("search_query") {
            param("search_term", query)
            resultCount?.let { param("result_count", it.toLong()) }
            filter?.let { param("filter", it) }
        }
    }

    /**
     * Track when a search result is selected
     */
    fun trackSearchResultSelected(
        trackId: String,
        query: String,
        position: Int? = null
    ) {
        analytics.logEvent("search_result_selected") {
            param("track_id", trackId)
            param("search_term", query)
            position?.let { param("position", it.toLong()) }
        }
    }

    /**
     * Track playlist creation
     */
    fun trackPlaylistCreated(
        playlistId: String,
        playlistName: String,
        isPublic: Boolean
    ) {
        analytics.logEvent("playlist_created") {
            param("playlist_id", playlistId)
            param("playlist_name", playlistName)
            param("is_public", if (isPublic) 1L else 0L)
        }
    }

    /**
     * Track playlist update
     */
    fun trackPlaylistUpdated(
        playlistId: String,
        playlistName: String
    ) {
        analytics.logEvent("playlist_updated") {
            param("playlist_id", playlistId)
            param("playlist_name", playlistName)
        }
    }

    /**
     * Track playlist deletion
     */
    fun trackPlaylistDeleted(playlistId: String) {
        analytics.logEvent("playlist_deleted") {
            param("playlist_id", playlistId)
        }
    }

    /**
     * Track when a song is added to a playlist
     */
    fun trackSongAddedToPlaylist(
        playlistId: String,
        songId: String,
        playlistName: String? = null
    ) {
        analytics.logEvent("song_added_to_playlist") {
            param("playlist_id", playlistId)
            param("song_id", songId)
            playlistName?.let { param("playlist_name", it) }
        }
    }

    /**
     * Track when a song is removed from a playlist
     */
    fun trackSongRemovedFromPlaylist(
        playlistId: String,
        songId: String
    ) {
        analytics.logEvent("song_removed_from_playlist") {
            param("playlist_id", playlistId)
            param("song_id", songId)
        }
    }
}


