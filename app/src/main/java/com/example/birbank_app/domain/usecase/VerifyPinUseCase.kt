package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.PinVerifyResult
import com.example.birbank_app.domain.repository.SessionRepository
import javax.inject.Inject

class VerifyPinUseCase @Inject constructor(private val repository: SessionRepository) {
    suspend operator fun invoke(pin: String): PinVerifyResult {
        if (repository.isPinCorrect(pin)) {
            repository.resetFailedAttempts()
            return PinVerifyResult.Success
        }
        val attempts = repository.incrementFailedAttempts()
        if (attempts >= MAX_ATTEMPTS) {
            repository.clear()
            return PinVerifyResult.Locked
        }
        return PinVerifyResult.Wrong(MAX_ATTEMPTS - attempts)
    }
    companion object {
        const val MAX_ATTEMPTS = 5
    }
}