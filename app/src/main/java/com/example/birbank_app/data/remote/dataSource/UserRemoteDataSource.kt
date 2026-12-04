package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.domain.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    fun observeProfile(phone: String): Flow<UserProfile> = callbackFlow {
        val registration = firestore.collection("users")
            .document(phone)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) {
                    close(NoSuchElementException("User not found"))
                    return@addSnapshotListener
                }
                try {
                    trySend(
                        UserProfile(
                            fullName = snapshot.get("fullName")?.toString().orEmpty(),
                            phone = phone,
                            cif = snapshot.get("cif")?.toString().orEmpty(),
                            isVerified = snapshot.getBoolean("isVerified") ?: false
                        )
                    )
                } catch (e: Exception) {
                    close(e)
                }
            }
        awaitClose { registration.remove() }
    }
}