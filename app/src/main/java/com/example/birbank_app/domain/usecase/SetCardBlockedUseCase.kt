package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.CardBlockRepository
import javax.inject.Inject

class SetCardBlockedUseCase @Inject constructor(
    private val repository: CardBlockRepository
) {
    suspend operator fun invoke(phone: String, cardId: String, isBlocked: Boolean): Result<Unit> =
        repository.setCardBlocked(phone = phone, cardId = cardId, isBlocked = isBlocked)
}