package com.soundflux.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.data.model.RecentlyPlayed
import kotlinx.coroutines.tasks.await
import java.util.UUID

class RecentlyPlayedRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    private val recentlyPlayedCollection
        get() = firestore.collection(FirebaseCollections.RECENTLY_PLAYED)

    suspend fun addEntry(entry: RecentlyPlayed): Result<RecentlyPlayed> = runCatching {
        val documentId = entryId(entry)
        recentlyPlayedCollection.document(documentId).set(entry).await()
        entry
    }

    suspend fun getRecentForUser(userId: String, limit: Long = 25): Result<List<RecentlyPlayed>> =
        runCatching {
            recentlyPlayedCollection
                .whereEqualTo("userId", userId)
                .orderBy("playedAt", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()
                .mapNotNull { it.toObject(RecentlyPlayed::class.java) }
        }

    suspend fun deleteEntry(userId: String, songId: String): Result<Unit> = runCatching {
        recentlyPlayedCollection.document("$userId-$songId").delete().await()
    }

    suspend fun clearUserHistory(userId: String): Result<Unit> = runCatching {
        val snapshots = recentlyPlayedCollection.whereEqualTo("userId", userId).get().await()
        snapshots.documents.forEach { it.reference.delete() }
    }

    private fun entryId(entry: RecentlyPlayed): String =
        if (entry.songId.isNotEmpty()) "${entry.userId}-${entry.songId}" else UUID.randomUUID().toString()
}

