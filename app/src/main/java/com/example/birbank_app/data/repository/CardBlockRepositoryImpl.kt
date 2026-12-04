package com.example.birbank_app.data.repository

import com.example.birbank_app.core.suspendRunCatching
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.repository.CardBlockRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CardBlockRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CardBlockRepository {
    private fun cardsCollection(phone: String) =
        if (phone.isNotBlank()) {
            firestore.collection("users").document(phone.trim()).collection("cards")
        } else {
            firestore.collection("cards")
        }
    override fun observeCards(phone: String): Flow<List<BankCard>> = callbackFlow {
        val registration = cardsCollection(phone)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { doc ->
                        doc.toObject(BankCard::class.java)?.copy(id = doc.id)
                    }
                    .orEmpty()
                trySend(list)
            }

        awaitClose { registration.remove() }
    }
    override fun observeCard(phone: String, cardId: String): Flow<BankCard?> = callbackFlow {
        val registration = cardsCollection(phone).document(cardId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val card = snapshot?.toObject(BankCard::class.java)?.copy(id = snapshot.id)
                trySend(card)
            }

        awaitClose { registration.remove() }
    }
    override suspend fun setCardBlocked(
        phone: String,
        cardId: String,
        isBlocked: Boolean
    ): Result<Unit> = suspendRunCatching {
        cardsCollection(phone)
            .document(cardId)
            .update("isBlocked", isBlocked)
            .await()
    }
}