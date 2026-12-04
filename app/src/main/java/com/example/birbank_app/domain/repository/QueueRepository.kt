package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.model.QueueReservation
import kotlinx.coroutines.flow.Flow

interface QueueRepository {
    fun observeReservations(phone: String): Flow<List<QueueReservation>>
    suspend fun createReservation(
        phone: String,
        customerType: CustomerType,
        serviceType: String,
        branchName: String,
        date: String,
        time: String
    ): Result<QueueReservation>
}