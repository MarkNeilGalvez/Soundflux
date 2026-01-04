package com.soundflux.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.data.model.Song
import kotlinx.coroutines.tasks.await

class SongRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    private val songsCollection
        get() = firestore.collection(FirebaseCollections.SONGS)

    suspend fun createSong(song: Song): Result<Song> = runCatching {
        songsCollection.document(song.id).set(song).await()
        song
    }

    suspend fun getSong(songId: String): Result<Song?> = runCatching {
        songsCollection.document(songId).get().await().toObject(Song::class.java)
    }

    suspend fun getSongs(limit: Long = 50): Result<List<Song>> = runCatching {
        songsCollection.limit(limit).get().await().mapNotNull { it.toObject(Song::class.java) }
    }

    suspend fun updateSong(song: Song): Result<Song> = runCatching {
        songsCollection.document(song.id).set(song).await()
        song
    }

    suspend fun deleteSong(songId: String): Result<Unit> = runCatching {
        songsCollection.document(songId).delete().await()
    }
}

