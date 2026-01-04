package com.soundflux.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.soundflux.data.firebase.FirebaseModule
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StorageRepository(
    private val storage: FirebaseStorage = FirebaseModule.storage
) {

    private val audioRoot get() = storage.reference.child("audio")
    private val imageRoot get() = storage.reference.child("images")

    suspend fun uploadSongAudio(bytes: ByteArray, contentType: String): Result<String> = runCatching {
        val id = UUID.randomUUID().toString()
        val ref = audioRoot.child("$id.mp3")
        val metadata = StorageMetadata.Builder().setContentType(contentType).build()
        ref.putBytes(bytes, metadata).await()
        ref.downloadUrl.await().toString()
    }

    suspend fun uploadCoverImage(uri: Uri, contentType: String): Result<String> = runCatching {
        val id = UUID.randomUUID().toString()
        val extension = when {
            contentType.contains("png") -> "png"
            contentType.contains("jpeg") || contentType.contains("jpg") -> "jpg"
            else -> "jpg"
        }
        val ref = imageRoot.child("$id.$extension")
        val metadata = StorageMetadata.Builder().setContentType(contentType).build()
        ref.putFile(uri, metadata).await()
        ref.downloadUrl.await().toString()
    }

    suspend fun uploadCoverImage(bytes: ByteArray, contentType: String): Result<String> = runCatching {
        val id = UUID.randomUUID().toString()
        val extension = when {
            contentType.contains("png") -> "png"
            contentType.contains("jpeg") || contentType.contains("jpg") -> "jpg"
            else -> "jpg"
        }
        val ref = imageRoot.child("$id.$extension")
        val metadata = StorageMetadata.Builder().setContentType(contentType).build()
        ref.putBytes(bytes, metadata).await()
        ref.downloadUrl.await().toString()
    }

    suspend fun deleteAssetByUrl(url: String): Result<Unit> = runCatching {
        storage.getReferenceFromUrl(url).delete().await()
    }
}