package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.repository.RecipientRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRecipientsUseCase @Inject constructor(private val repository: RecipientRepository) {
    operator fun invoke(phoneNumber: String): Flow<List<Recipient>> =
        repository.observeFrequentRecipients(phoneNumber)
}