package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.CardRemoteDataSource
import com.example.birbank_app.data.remote.dataSource.TransactionRemoteDataSource
import com.example.birbank_app.data.remote.dto.BankCardDto
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val cardRemote: CardRemoteDataSource,
    private val transactionRemote: TransactionRemoteDataSource
) : TransactionRepository {
    override fun observeCardTransactions(
        phoneNumber: String,
        cardId: String
    ): Flow<List<Transaction>> =
        transactionRemote.observeCardTransactions(phoneNumber, cardId, TRANSACTIONS_LIMIT)
            .map { list -> list.map { it.toDomain() } }
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeHistory(phoneNumber: String): Flow<List<Transaction>> =
        cardRemote.observeCards(phoneNumber).flatMapLatest { cards ->
            if (cards.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(cards.map { card -> observeTaggedTransactions(phoneNumber, card) }) { perCard ->
                    perCard.toList().flatten()
                }
            }
        }
    private fun observeTaggedTransactions(
        phoneNumber: String,
        card: BankCardDto
    ): Flow<List<Transaction>> {
        val cardLast4 = card.maskedNumber.takeLast(4)
        return transactionRemote.observeCardTransactions(phoneNumber, card.id, TRANSACTIONS_LIMIT)
            .map { list -> list.map { it.toDomain(cardLast4 = cardLast4) } }
    }
    private companion object {
        const val TRANSACTIONS_LIMIT = 100L
    }
}