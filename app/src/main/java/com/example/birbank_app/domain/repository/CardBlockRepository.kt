package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.BankCard
import kotlinx.coroutines.flow.Flow

interface CardBlockRepository {
    fun observeCards(phone: String): Flow<List<BankCard>>
    fun observeCard(phone: String, cardId: String): Flow<BankCard?>
    suspend fun setCardBlocked(phone: String, cardId: String, isBlocked: Boolean): Result<Unit>
}