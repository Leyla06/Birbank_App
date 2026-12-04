package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.Session

interface SessionRepository {
    suspend fun getSession(): Session?
    suspend fun saveSession(phoneNumber: String)
    suspend fun savePin(pin: String)
    suspend fun isPinCorrect(pin: String): Boolean
    suspend fun setBiometricEnabled(enabled: Boolean)
    suspend fun incrementFailedAttempts(): Int
    suspend fun resetFailedAttempts()
    suspend fun saveFullName(name: String)
    suspend fun clear()
    suspend fun signOut()
}