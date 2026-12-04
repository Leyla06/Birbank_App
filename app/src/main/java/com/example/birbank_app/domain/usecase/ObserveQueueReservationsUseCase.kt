package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.QueueReservation
import com.example.birbank_app.domain.repository.QueueRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveQueueReservationsUseCase @Inject constructor(
    private val repository: QueueRepository
) {
    operator fun invoke(phone: String): Flow<List<QueueReservation>> =
        repository.observeReservations(phone)
}