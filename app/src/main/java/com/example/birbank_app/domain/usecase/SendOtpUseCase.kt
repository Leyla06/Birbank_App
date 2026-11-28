package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.AuthRepository
import javax.inject.Inject

class SendOtpUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(phoneNumber: String) = repository.sendOtp(phoneNumber)
}