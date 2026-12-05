package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.EdvAccount
import com.example.birbank_app.domain.repository.EdvRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveEdvAccountUseCase @Inject constructor(private val repository: EdvRepository) {
    operator fun invoke(phoneNumber: String): Flow<EdvAccount> =
        repository.observeAccount(phoneNumber)
}