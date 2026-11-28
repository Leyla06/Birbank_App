package com.example.birbank_app.data.remote.dataSource

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TransferRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun create(senderPhone: String, data: Map<String, Any>): String {
        val doc = firestore
            .collection("users")
            .document(senderPhone)
            .collection("transfers")
            .document()
        doc.set(data).await()
        return doc.id
    }
}