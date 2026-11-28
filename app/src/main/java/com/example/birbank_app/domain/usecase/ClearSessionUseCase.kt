package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.SessionRepository
import javax.inject.Inject

class ClearSessionUseCase @Inject constructor(private val repository: SessionRepository) {
    suspend operator fun invoke() = repository.clear()
}