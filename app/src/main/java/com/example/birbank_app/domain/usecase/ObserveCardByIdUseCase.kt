package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCardByIdUseCase @Inject constructor(private val repository: CardRepository) {
    operator fun invoke(phoneNumber: String, cardId: String): Flow<BankCard?> =
        repository.observeCard(phoneNumber, cardId)
}