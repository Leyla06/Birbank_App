package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.UserProfile
import com.example.birbank_app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveProfileUseCase @Inject constructor(private val repository: UserRepository) {
    operator fun invoke(phone: String): Flow<UserProfile> = repository.observeProfile(phone)
}