package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.Recipient
import kotlinx.coroutines.flow.Flow

interface RecipientRepository {
    fun observeFrequentRecipients(phoneNumber: String): Flow<List<Recipient>>
    suspend fun saveFrequentRecipient(phoneNumber: String, recipient: Recipient)
}