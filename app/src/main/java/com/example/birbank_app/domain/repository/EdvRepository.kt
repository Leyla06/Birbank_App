package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.EdvAccount
import com.example.birbank_app.domain.model.EdvReceipt
import kotlinx.coroutines.flow.Flow

interface EdvRepository {
    fun observeAccount(phoneNumber: String): Flow<EdvAccount>
    fun observeReceipts(phoneNumber: String): Flow<List<EdvReceipt>>
    suspend fun setJoined(phoneNumber: String, joined: Boolean)
    suspend fun setHiddenOnHome(phoneNumber: String, hidden: Boolean)
    suspend fun setAutoAddReceipts(phoneNumber: String, enabled: Boolean)
    suspend fun saveFiscalId(phoneNumber: String, fiscalId: String)
}