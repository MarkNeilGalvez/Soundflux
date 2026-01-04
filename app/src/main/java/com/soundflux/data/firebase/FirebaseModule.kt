package com.soundflux.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.storage.FirebaseStorage

object FirebaseModule {

    val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance().apply {
            setLanguageCode("en")
        }
    }

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .build()
                )
                .build()
            firestoreSettings = settings
        }
    }

    val storage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
    }
}
