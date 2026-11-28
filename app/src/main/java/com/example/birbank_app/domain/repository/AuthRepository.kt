package com.example.birbank_app.domain.repository

interface AuthRepository {
    suspend fun sendOtp(phoneNumber: String)
    suspend fun verifyOtp(phoneNumber: String, code: String): Boolean
}