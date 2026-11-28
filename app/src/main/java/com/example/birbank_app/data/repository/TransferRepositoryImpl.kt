package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toFirestoreMap
import com.example.birbank_app.data.remote.dataSource.TransferRemoteDataSource
import com.example.birbank_app.domain.model.CardNotFoundException
import com.example.birbank_app.domain.model.CurrencyMismatchException
import com.example.birbank_app.domain.model.InsufficientFundsException
import com.example.birbank_app.domain.model.Transfer
import com.example.birbank_app.domain.repository.TransferRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class TransferRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : TransferRepository {
    private enum class Outcome { SUCCESS, CARD_NOT_FOUND, CURRENCY_MISMATCH, INSUFFICIENT_FUNDS }
    override suspend fun createTransfer(transfer: Transfer): Result<String> {
        return try {
            val userRef = firestore.collection(USERS).document(transfer.senderPhone)
            val cardRef = userRef.collection(CARDS).document(transfer.sourceCardId)
            val transferRef = userRef.collection(TRANSFERS).document()
            val historyRef = cardRef.collection(HISTORY).document()

            val outcome = withTimeout(TIMEOUT_MS) {
                firestore.runTransaction { tx ->
                    val card = tx.get(cardRef)
                    when {
                        !card.exists() -> Outcome.CARD_NOT_FOUND
                        !(card.getString("currency") ?: DEFAULT_CURRENCY)
                            .equals(transfer.currency.name, ignoreCase = true) -> Outcome.CURRENCY_MISMATCH
                        else -> {
                            val balanceMinor = Math.round((card.getDouble("balance") ?: 0.0) * 100)
                            if (balanceMinor < transfer.amountMinor) {
                                Outcome.INSUFFICIENT_FUNDS
                            } else {
                                tx.update(cardRef, "balance", (balanceMinor - transfer.amountMinor) / 100.0)
                                tx.set(transferRef, transfer.toFirestoreMap())
                                tx.set(historyRef, historyMap(transfer))
                                Outcome.SUCCESS
                            }
                        }
                    }
                }.await()
            }

            when (outcome) {
                Outcome.SUCCESS -> Result.success(transferRef.id)
                Outcome.CARD_NOT_FOUND -> Result.failure(CardNotFoundException())
                Outcome.CURRENCY_MISMATCH -> Result.failure(CurrencyMismatchException())
                Outcome.INSUFFICIENT_FUNDS -> Result.failure(InsufficientFundsException())
            }
        } catch (e: TimeoutCancellationException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun historyMap(transfer: Transfer): Map<String, Any> = mapOf(
        "title" to transfer.recipient,
        "category" to "OTHER",
        "type" to "EXPENSE",
        "amount" to transfer.amountMinor / 100.0,
        "currency" to transfer.currency.name,
        "createdAt" to FieldValue.serverTimestamp()
    )

    private companion object {
        const val USERS = "users"
        const val CARDS = "cards"
        const val TRANSFERS = "transfers"
        const val HISTORY = "transaction"
        const val DEFAULT_CURRENCY = "AZN"
        const val TIMEOUT_MS = 15_000L
    }
}