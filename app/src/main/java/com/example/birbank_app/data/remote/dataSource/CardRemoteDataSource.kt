package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.dto.BankCardDto
import com.example.birbank_app.data.remote.dto.CardDetailsDto
import com.example.birbank_app.data.remote.dto.TransactionDto
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CardRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeCard(phoneNumber: String, cardId: String): Flow<BankCardDto?> = callbackFlow {
        val registration = cardRef(phoneNumber, cardId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(BankCardDto::class.java))
            }
        awaitClose { registration.remove() }
    }

    fun observeTransactions(
        phoneNumber: String,
        cardId: String,
        limit: Long
    ): Flow<List<TransactionDto>> = callbackFlow {
        val registration = cardRef(phoneNumber, cardId)
            .collection("transaction")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(TransactionDto::class.java).orEmpty())
            }
        awaitClose { registration.remove() }
    }
    suspend fun getDetails(phoneNumber: String, cardId: String): CardDetailsDto? {
        val doc = cardRef(phoneNumber, cardId)
            .collection("secure")
            .document("details")
            .get()
            .await()
        if (!doc.exists()) return null
        return CardDetailsDto(
            number = doc.get("number")?.toString().orEmpty(),
            expiry = doc.get("expiry")?.toString().orEmpty(),
            cvv = doc.get("cvv")?.toString().orEmpty()
        )
    }
    suspend fun updateName(phoneNumber: String, cardId: String, name: String) {
        cardRef(phoneNumber, cardId).update("name", name).await()
    }
    suspend fun updateReceiveTransfers(phoneNumber: String, cardId: String, enabled: Boolean) {
        cardRef(phoneNumber, cardId).update("receiveTransfersEnabled", enabled).await()
    }
    private fun cardRef(phoneNumber: String, cardId: String): DocumentReference =
        firestore.collection("users").document(phoneNumber).collection("cards").document(cardId)
}