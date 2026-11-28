package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.SessionRepository
import javax.inject.Inject

class SaveFullNameUseCase @Inject constructor(private val repository: SessionRepository) {
    suspend operator fun invoke(name: String) = repository.saveFullName(name)
}