package com.soundflux.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.data.model.Favorite
import kotlinx.coroutines.tasks.await

class FavoritesRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    private val favoritesCollection
        get() = firestore.collection(FirebaseCollections.FAVORITES)

    private fun documentId(userId: String, songId: String) = "${userId}_$songId"

    suspend fun addFavorite(favorite: Favorite): Result<Favorite> = runCatching {
        favoritesCollection.document(documentId(favorite.userId, favorite.songId))
            .set(favorite).await()
        favorite
    }

    suspend fun getFavoritesForUser(userId: String): Result<List<Favorite>> = runCatching {
        favoritesCollection.whereEqualTo("userId", userId).get().await()
            .mapNotNull { it.toObject(Favorite::class.java) }
    }

    suspend fun deleteFavorite(userId: String, songId: String): Result<Unit> = runCatching {
        favoritesCollection.document(documentId(userId, songId)).delete().await()
    }
}

