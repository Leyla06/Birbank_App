package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.CardRepository
import javax.inject.Inject

class SetCardBlockedUseCase @Inject constructor(private val repository: CardRepository) {
    suspend operator fun invoke(phone: String, cardId: String, isBlocked: Boolean) =
        repository.setCardBlocked(phone, cardId, isBlocked)
}