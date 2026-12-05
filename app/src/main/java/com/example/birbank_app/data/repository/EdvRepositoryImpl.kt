package com.example.birbank_app.data.repository

import com.example.birbank_app.data.remote.dataSource.EdvRemoteDataSource
import com.example.birbank_app.domain.model.EdvAccount
import com.example.birbank_app.domain.model.EdvReceipt
import com.example.birbank_app.domain.repository.EdvRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class EdvRepositoryImpl @Inject constructor(
    private val remote: EdvRemoteDataSource
) : EdvRepository {
    override fun observeAccount(phoneNumber: String): Flow<EdvAccount> =
        remote.observeAccount(phoneNumber)

    override fun observeReceipts(phoneNumber: String): Flow<List<EdvReceipt>> =
        remote.observeReceipts(phoneNumber)

    override suspend fun setJoined(phoneNumber: String, joined: Boolean) =
        remote.updateUserField(phoneNumber, "edvJoined", joined)

    override suspend fun setHiddenOnHome(phoneNumber: String, hidden: Boolean) =
        remote.updateUserField(phoneNumber, "edvHidden", hidden)

    override suspend fun setAutoAddReceipts(phoneNumber: String, enabled: Boolean) =
        remote.updateUserField(phoneNumber, "edvAutoReceipts", enabled)

    override suspend fun saveFiscalId(phoneNumber: String, fiscalId: String) =
        remote.updateUserField(phoneNumber, "fiscalId", fiscalId)
}