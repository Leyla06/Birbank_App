package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.model.QueueReservation
import com.example.birbank_app.domain.repository.QueueRepository
import javax.inject.Inject

class CreateQueueReservationUseCase @Inject constructor(
    private val repository: QueueRepository
) {
    suspend operator fun invoke(
        phone: String,
        customerType: CustomerType,
        serviceType: String,
        branchName: String,
        date: String,
        time: String
    ): Result<QueueReservation> = repository.createReservation(
        phone = phone,
        customerType = customerType,
        serviceType = serviceType,
        branchName = branchName,
        date = date,
        time = time
    )
}