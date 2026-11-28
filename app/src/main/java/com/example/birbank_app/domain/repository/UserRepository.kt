package com.example.birbank_app.domain.repository

interface UserRepository {
    suspend fun createUserIfNotExists(phoneNumber: String)
    suspend fun getFullName(phoneNumber: String): String?
}