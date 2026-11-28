package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(phoneNumber: String, code: String): Boolean =
        repository.verifyOtp(phoneNumber, code)
}