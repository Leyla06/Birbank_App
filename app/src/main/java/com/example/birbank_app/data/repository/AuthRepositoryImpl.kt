package com.example.birbank_app.data.repository

import com.example.birbank_app.data.local.OtpLocalDataSource
import com.example.birbank_app.data.notification.OtpNotificationDataSource
import com.example.birbank_app.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(private val local: OtpLocalDataSource, private val notifier: OtpNotificationDataSource)
    : AuthRepository {
    override suspend fun sendOtp(phoneNumber: String) {
        delay(2000)
        val code = local.generateAndSave(phoneNumber)
        notifier.show(code)
    }

    override suspend fun verifyOtp(phoneNumber: String, code: String): Boolean {
        delay(1000)
        return local.verify(phoneNumber, code)
    }
}