package com.example.birbank_app.data.local

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OtpLocalDataSource @Inject constructor() {
    private data class Entry(val code: String, val expiresAt: Long)
    private val store = ConcurrentHashMap<String, Entry>()
    fun generateAndSave(phoneNumber: String): String {
        store[phoneNumber] = Entry(FAKE_OTP_CODE, System.currentTimeMillis() + VALIDITY_MS)
        return FAKE_OTP_CODE
    }
    fun verify(phoneNumber: String, code: String): Boolean {
        val entry = store[phoneNumber] ?: return false
        val valid = entry.code == code && System.currentTimeMillis() <= entry.expiresAt
        if (valid) store.remove(phoneNumber)
        return valid
    }
    private companion object {
        const val FAKE_OTP_CODE = "634829"
        const val VALIDITY_MS = 3 * 60 * 1000L
    }
}