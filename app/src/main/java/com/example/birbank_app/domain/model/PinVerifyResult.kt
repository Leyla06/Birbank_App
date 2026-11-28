package com.example.birbank_app.domain.model

sealed interface PinVerifyResult {
    data object Success : PinVerifyResult
    data class Wrong(val remainingAttempts: Int) : PinVerifyResult
    data object Locked : PinVerifyResult
}