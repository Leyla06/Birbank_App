package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.repository.CardRepository
import javax.inject.Inject

class GetCardDetailsUseCase @Inject constructor(private val repository: CardRepository) {
    suspend operator fun invoke(phoneNumber: String, cardId: String): CardDetails =
        repository.getCardDetails(phoneNumber, cardId)
}