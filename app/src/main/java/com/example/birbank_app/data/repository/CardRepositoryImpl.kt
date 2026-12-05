package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.CardRemoteDataSource
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.model.DuplicateCardException
import com.example.birbank_app.domain.model.NewCard
import com.example.birbank_app.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import javax.inject.Inject

class CardRepositoryImpl @Inject constructor(
    private val remote: CardRemoteDataSource
) : CardRepository {
    override fun observeCards(phoneNumber: String): Flow<List<BankCard>> =
        remote.observeCards(phoneNumber).map { list -> list.map { it.toDomain() } }
    override fun observeCard(phoneNumber: String, cardId: String): Flow<BankCard?> =
        remote.observeCard(phoneNumber, cardId).map { it?.toDomain() }
    override suspend fun getCardDetails(phoneNumber: String, cardId: String): CardDetails =
        remote.getDetails(phoneNumber, cardId)?.toDomain()
            ?: throw NoSuchElementException("Card details not found")
    override suspend fun renameCard(phoneNumber: String, cardId: String, name: String) =
        remote.updateName(phoneNumber, cardId, name)
    override suspend fun setReceiveTransfers(phoneNumber: String, cardId: String, enabled: Boolean) =
        remote.updateReceiveTransfers(phoneNumber, cardId, enabled)
    override suspend fun setCardBlocked(phone: String, cardId: String, isBlocked: Boolean) =
        remote.updateBlocked(phone, cardId, isBlocked)
    override suspend fun addCard(phoneNumber: String, card: NewCard) {
        val added = withTimeoutOrNull(ADD_TIMEOUT_MS) {
            remote.addCard(phoneNumber, card.name, card.maskedNumber, card.formattedExpiry)
        } ?: throw IOException("Adding the card timed out")

        if (!added) throw DuplicateCardException()
    }

    private companion object {
        const val ADD_TIMEOUT_MS = 15_000L
    }
}