package com.soundflux.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.data.model.User
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {

    private val usersCollection
        get() = firestore.collection(FirebaseCollections.USERS)

    suspend fun createUser(user: User): Result<User> = runCatching {
        usersCollection.document(user.id).set(user).await()
        user
    }

    suspend fun getUser(userId: String): Result<User?> = runCatching {
        val snapshot = usersCollection.document(userId).get().await()
        snapshot.toObject(User::class.java)
    }

    suspend fun updateUser(user: User): Result<User> = runCatching {
        usersCollection.document(user.id).set(user).await()
        user
    }

    suspend fun deleteUser(userId: String): Result<Unit> = runCatching {
        usersCollection.document(userId).delete().await()
    }
}

