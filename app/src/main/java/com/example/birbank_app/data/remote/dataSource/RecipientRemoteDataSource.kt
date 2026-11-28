package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.dto.RecipientDto
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class RecipientRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun collection(phoneNumber: String) =
        firestore.collection("users").document(phoneNumber).collection("frequent_recipients")
    fun observeFrequentRecipients(phoneNumber: String): Flow<List<RecipientDto>> = callbackFlow {
        val registration = collection(phoneNumber).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObjects(RecipientDto::class.java).orEmpty())
        }
        awaitClose { registration.remove() }
    }
    suspend fun upsert(phoneNumber: String, target: String, type: String, name: String?) {
        val data = hashMapOf<String, Any>(
            "target" to target,
            "type" to type,
            "lastUsedAt" to FieldValue.serverTimestamp()
        )
        if (name != null) data["name"] = name
        collection(phoneNumber).document(target).set(data, SetOptions.merge()).await()
    }
}