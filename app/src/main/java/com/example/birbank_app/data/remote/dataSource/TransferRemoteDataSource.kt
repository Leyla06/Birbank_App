package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.mapper.toFirestoreMap
import com.example.birbank_app.data.mapper.toHistoryMap
import com.example.birbank_app.data.remote.FirestoreCollections.CARDS
import com.example.birbank_app.data.remote.FirestoreCollections.TRANSACTIONS
import com.example.birbank_app.data.remote.FirestoreCollections.TRANSFERS
import com.example.birbank_app.data.remote.FirestoreCollections.USERS
import com.example.birbank_app.data.remote.dto.TransferOutcome
import com.example.birbank_app.data.remote.dto.TransferResponse
import com.example.birbank_app.domain.model.Transfer
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class TransferRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun createTransfer(transfer: Transfer): TransferResponse {
        val userRef = firestore.collection(USERS).document(transfer.senderPhone)
        val cardRef = userRef.collection(CARDS).document(transfer.sourceCardId)
        val transferRef = userRef.collection(TRANSFERS).document()
        val historyRef = cardRef.collection(TRANSACTIONS).document()
        val outcome = firestore.runTransaction { tx ->
            val card = tx.get(cardRef)
            when {
                !card.exists() -> TransferOutcome.CARD_NOT_FOUND
                !(card.getString("currency") ?: DEFAULT_CURRENCY)
                    .equals(transfer.currency.name, ignoreCase = true) ->
                    TransferOutcome.CURRENCY_MISMATCH
                else -> {
                    val balanceMinor = Math.round((card.getDouble("balance") ?: 0.0) * 100)
                    if (balanceMinor < transfer.amountMinor) {
                        TransferOutcome.INSUFFICIENT_FUNDS
                    } else {
                        tx.update(cardRef, "balance", (balanceMinor - transfer.amountMinor) / 100.0)
                        tx.set(transferRef, transfer.toFirestoreMap())
                        tx.set(historyRef, transfer.toHistoryMap())
                        TransferOutcome.SUCCESS
                    }
                }
            }
        }.await()
        return TransferResponse(outcome, transferRef.id)
    }
    private companion object {
        const val DEFAULT_CURRENCY = "AZN"
    }
}