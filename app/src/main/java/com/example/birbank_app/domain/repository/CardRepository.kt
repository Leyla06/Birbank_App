package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.model.NewCard
import kotlinx.coroutines.flow.Flow

interface CardRepository {
    fun observeCards(phoneNumber: String): Flow<List<BankCard>>
    fun observeCard(phoneNumber: String, cardId: String): Flow<BankCard?>
    suspend fun getCardDetails(phoneNumber: String, cardId: String): CardDetails
    suspend fun renameCard(phoneNumber: String, cardId: String, name: String)
    suspend fun setReceiveTransfers(phoneNumber: String, cardId: String, enabled: Boolean)
    suspend fun setCardBlocked(phone: String, cardId: String, isBlocked: Boolean)
    suspend fun addCard(phoneNumber: String, card: NewCard)
}