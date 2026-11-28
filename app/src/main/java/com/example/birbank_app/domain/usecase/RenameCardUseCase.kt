package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.CardRepository
import javax.inject.Inject

class RenameCardUseCase @Inject constructor(private val repository: CardRepository) {
    suspend operator fun invoke(phoneNumber: String, cardId: String, name: String) =
        repository.renameCard(phoneNumber, cardId, name)
}