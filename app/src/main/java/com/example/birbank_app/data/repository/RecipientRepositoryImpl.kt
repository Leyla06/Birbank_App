package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.RecipientRemoteDataSource
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.repository.RecipientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecipientRepositoryImpl @Inject constructor(
    private val remote: RecipientRemoteDataSource
) : RecipientRepository {

    override fun observeFrequentRecipients(phoneNumber: String): Flow<List<Recipient>> =
        remote.observeFrequentRecipients(phoneNumber).map { list ->
            list.sortedByDescending { it.lastUsedAt?.seconds ?: 0L }
                .take(MAX_RECIPIENTS)
                .map { it.toDomain() }
        }

    override suspend fun saveFrequentRecipient(phoneNumber: String, recipient: Recipient) =
        remote.upsert(
            phoneNumber = phoneNumber,
            target = recipient.target,
            type = recipient.type.name,
            name = recipient.name
        )

    private companion object {
        const val MAX_RECIPIENTS = 8
    }
}