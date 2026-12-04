package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveHistoryUseCase @Inject constructor(private val repository: TransactionRepository) {
    operator fun invoke(phoneNumber: String): Flow<List<Transaction>> =
        repository.observeHistory(phoneNumber)
}