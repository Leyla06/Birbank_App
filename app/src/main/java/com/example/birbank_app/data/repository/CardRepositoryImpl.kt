package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.CardRemoteDataSource
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.repository.CardRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CardRepositoryImpl @Inject constructor(
    private val remote: CardRemoteDataSource
) : CardRepository {
    override fun observeCard(phoneNumber: String, cardId: String): Flow<BankCard?> =
        remote.observeCard(phoneNumber, cardId).map { it?.toDomain() }
    override fun observeTransactions(phoneNumber: String, cardId: String): Flow<List<Transaction>> =
        remote.observeTransactions(phoneNumber, cardId, TRANSACTIONS_LIMIT)
            .map { list -> list.map { it.toDomain() } }
    override suspend fun getCardDetails(phoneNumber: String, cardId: String): CardDetails =
        remote.getDetails(phoneNumber, cardId)?.toDomain()
            ?: throw NoSuchElementException("Card details not found")
    override suspend fun renameCard(phoneNumber: String, cardId: String, name: String) =
        remote.updateName(phoneNumber, cardId, name)
    override suspend fun setReceiveTransfers(phoneNumber: String, cardId: String, enabled: Boolean) =
        remote.updateReceiveTransfers(phoneNumber, cardId, enabled)
    private companion object {
        const val TRANSACTIONS_LIMIT = 100L
    }
}