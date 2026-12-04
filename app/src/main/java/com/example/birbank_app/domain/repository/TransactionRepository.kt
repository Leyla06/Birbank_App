package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeHistory(phoneNumber: String): Flow<List<Transaction>>
    fun observeCardTransactions(phoneNumber: String, cardId: String): Flow<List<Transaction>>
}