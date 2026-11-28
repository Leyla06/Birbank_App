package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface CardRepository {
    fun observeCard(phoneNumber: String, cardId: String): Flow<BankCard?>
    fun observeTransactions(phoneNumber: String, cardId: String): Flow<List<Transaction>>
    suspend fun getCardDetails(phoneNumber: String, cardId: String): CardDetails
    suspend fun renameCard(phoneNumber: String, cardId: String, name: String)
    suspend fun setReceiveTransfers(phoneNumber: String, cardId: String, enabled: Boolean)
}