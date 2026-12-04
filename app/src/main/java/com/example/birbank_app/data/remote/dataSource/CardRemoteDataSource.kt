package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.FirestoreCollections.CARDS
import com.example.birbank_app.data.remote.FirestoreCollections.USERS
import com.example.birbank_app.data.remote.dto.BankCardDto
import com.example.birbank_app.data.remote.dto.CardDetailsDto
import com.example.birbank_app.data.remote.observeObject
import com.example.birbank_app.data.remote.observeObjects
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CardRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeCards(phoneNumber: String): Flow<List<BankCardDto>> =
        cardsRef(phoneNumber).observeObjects<BankCardDto>()
    fun observeCard(phoneNumber: String, cardId: String): Flow<BankCardDto?> =
        cardRef(phoneNumber, cardId).observeObject<BankCardDto>()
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
    private fun cardsRef(phoneNumber: String): CollectionReference =
        firestore.collection(USERS).document(phoneNumber).collection(CARDS)
    private fun cardRef(phoneNumber: String, cardId: String): DocumentReference =
        cardsRef(phoneNumber).document(cardId)
    fun updateBlocked(phone: String, cardId: String, isBlocked: Boolean) {
        firestore.collection("users")
            .document(phone)
            .collection("cards")
            .document(cardId)
            .update("isBlocked", isBlocked)
    }
}