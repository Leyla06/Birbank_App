package com.example.birbank_app.domain.model

data class UserProfile(
    val fullName: String,
    val phone: String,
    val cif: String,
    val isVerified: Boolean
)