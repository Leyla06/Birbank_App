package com.example.birbank_app.domain.usecase

import com.example.birbank_app.core.suspendRunCatching
import com.example.birbank_app.domain.repository.AuthRepository
import com.example.birbank_app.domain.repository.SessionRepository
import com.example.birbank_app.domain.repository.UserRepository
import javax.inject.Inject

class SignInWithOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(phoneNumber: String, code: String): Boolean {
        if (!authRepository.verifyOtp(phoneNumber, code)) return false
        userRepository.createUserIfNotExists(phoneNumber)
        sessionRepository.saveSession(phoneNumber)
        suspendRunCatching { userRepository.getFullName(phoneNumber) }
            .getOrNull()
            ?.let { sessionRepository.saveFullName(it) }
        return true
    }
}