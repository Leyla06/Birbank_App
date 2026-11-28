package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.Transfer

interface TransferRepository {
    suspend fun createTransfer(transfer: Transfer): Result<String>
}