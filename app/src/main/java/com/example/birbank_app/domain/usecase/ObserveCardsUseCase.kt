package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCardsUseCase @Inject constructor(private val repository: HomeRepository) {
    operator fun invoke(phoneNumber: String): Flow<List<BankCard>> =
        repository.observeCards(phoneNumber)
}