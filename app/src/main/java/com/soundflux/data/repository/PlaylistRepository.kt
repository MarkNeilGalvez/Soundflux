package com.soundflux.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.data.model.Playlist
import com.soundflux.data.room.CachedPlaylistDao
import com.soundflux.data.room.toCachedEntity
import com.soundflux.data.room.toPlaylist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PlaylistRepository(
    private val cacheDao: CachedPlaylistDao? = null,
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    private val playlistsCollection
        get() = firestore.collection(FirebaseCollections.PLAYLISTS)

    suspend fun createPlaylist(playlist: Playlist): Result<Playlist> = runCatching {
        playlistsCollection.document(playlist.id).set(playlist).await()
        playlist
    }

    suspend fun getPlaylist(id: String): Result<Playlist?> = runCatching {
        playlistsCollection.document(id).get().await().toObject(Playlist::class.java)
    }

    suspend fun getPlaylistsForUser(userId: String): Result<List<Playlist>> = runCatching {
        playlistsCollection.whereEqualTo("ownerId", userId).get().await()
            .mapNotNull { it.toObject(Playlist::class.java) }
    }

    suspend fun addSongToPlaylist(playlistId: String, songId: String): Result<Unit> = runCatching {
        playlistsCollection.document(playlistId)
            .update("songIds", FieldValue.arrayUnion(songId))
            .await()
    }

    suspend fun removeSongFromPlaylist(playlistId: String, songId: String): Result<Unit> = runCatching {
        playlistsCollection.document(playlistId)
            .update("songIds", FieldValue.arrayRemove(songId))
            .await()
    }

    suspend fun updatePlaylist(playlist: Playlist): Result<Playlist> = runCatching {
        playlistsCollection.document(playlist.id).update(
            "name", playlist.name,
            "description", playlist.description,
            "isPublic", playlist.isPublic,
            "updatedAt", playlist.updatedAt
        ).await()
        playlist
    }

    suspend fun deletePlaylist(id: String): Result<Unit> = runCatching {
        playlistsCollection.document(id).delete().await()
    }

    fun observeCachedPlaylists(userId: String): Flow<List<Playlist>>? =
        cacheDao?.observePlaylists(userId)?.map { entities ->
            entities.map { it.toPlaylist() }
        }

    suspend fun cachePlaylists(userId: String, playlists: List<Playlist>) {
        cacheDao?.let { dao ->
            dao.clearForUser(userId)
            if (playlists.isNotEmpty()) {
                dao.upsert(playlists.map { it.toCachedEntity() })
            }
        }
    }
}

