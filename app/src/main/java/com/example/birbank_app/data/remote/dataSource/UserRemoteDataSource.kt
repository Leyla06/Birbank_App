package com.example.birbank_app.data.remote.dataSource

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRemoteDataSource @Inject constructor(private val firestore: FirebaseFirestore) {
    suspend fun createIfNotExists(phoneNumber: String) {
        val ref = firestore.collection("users").document(phoneNumber)
        val snapshot = ref.get().await()
        if (!snapshot.exists()) {
            ref.set(
                mapOf(
                    "phoneNumber" to phoneNumber,
                    "edvBalance" to 0.0
                )
            ).await()
        }
    }
    suspend fun getFullName(phoneNumber: String): String? =
        firestore.collection("users").document(phoneNumber).get().await()
            .getString("fullName")
            ?.takeIf { it.isNotBlank() }
}