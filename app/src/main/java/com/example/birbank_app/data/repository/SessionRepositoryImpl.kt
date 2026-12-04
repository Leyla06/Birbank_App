package com.example.birbank_app.data.repository

import com.example.birbank_app.data.local.SessionLocalDataSource
import com.example.birbank_app.data.security.PinHasher
import com.example.birbank_app.domain.model.Session
import com.example.birbank_app.domain.repository.SessionRepository
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val local: SessionLocalDataSource
) : SessionRepository {
    override suspend fun getSession(): Session? {
        val phone = local.getPhone() ?: return null
        if (local.getPinHash() == null) return null
        return Session(phone, local.isBiometricEnabled(), local.getFullName())
    }
    override suspend fun saveSession(phoneNumber: String) {
        local.clear()
        local.savePhone(phoneNumber)
    }
    override suspend fun savePin(pin: String) {
        val salt = PinHasher.newSalt()
        local.savePinHash(PinHasher.hash(pin, salt), salt)
    }
    override suspend fun isPinCorrect(pin: String): Boolean {
        val (hash, salt) = local.getPinHash() ?: return false
        return PinHasher.matches(pin, salt, hash)
    }
    override suspend fun setBiometricEnabled(enabled: Boolean) =
        local.setBiometricEnabled(enabled)
    override suspend fun incrementFailedAttempts(): Int {
        val next = local.getFailedAttempts() + 1
        local.setFailedAttempts(next)
        return next
    }
    override suspend fun saveFullName(name: String) = local.saveFullName(name)
    override suspend fun resetFailedAttempts() = local.setFailedAttempts(0)
    override suspend fun clear() = local.clear()
    override suspend fun signOut() = clear()
}