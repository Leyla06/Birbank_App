package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.CardRemoteDataSource
import com.example.birbank_app.data.remote.dataSource.HomeRemoteDataSource
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.repository.HistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val homeRemote: HomeRemoteDataSource,
    private val cardRemote: CardRemoteDataSource
) : HistoryRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeHistory(phoneNumber: String): Flow<List<Transaction>> =
        homeRemote.observeCards(phoneNumber).flatMapLatest { cards ->
            if (cards.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    cards.map { card ->
                        cardRemote.observeTransactions(phoneNumber, card.id, PER_CARD_LIMIT)
                            .map { list ->
                                list.map { it.toDomain(cardLast4 = card.maskedNumber.takeLast(4)) }
                            }
                    }
                ) { perCard -> perCard.toList().flatten() }
            }
        }
    private companion object {
        const val PER_CARD_LIMIT = 100L
    }
}