package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.UserRepository
import javax.inject.Inject

class GetFullNameUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(phoneNumber: String): String? = repository.getFullName(phoneNumber)
}