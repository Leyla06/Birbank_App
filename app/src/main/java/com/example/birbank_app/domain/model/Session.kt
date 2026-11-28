package com.example.birbank_app.domain.model

data class Session(
    val phoneNumber: String,
    val biometricEnabled: Boolean,
    val fullName: String? = null
)