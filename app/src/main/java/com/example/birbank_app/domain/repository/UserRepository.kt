package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun createUserIfNotExists(phoneNumber: String)
    suspend fun getFullName(phoneNumber: String): String?
    fun observeProfile(phone: String): Flow<UserProfile>
}