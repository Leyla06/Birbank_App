package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCardTransactionsUseCase @Inject constructor(private val repository: CardRepository) {
    operator fun invoke(phoneNumber: String, cardId: String): Flow<List<Transaction>> =
        repository.observeTransactions(phoneNumber, cardId)
}