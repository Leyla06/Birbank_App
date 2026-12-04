package com.example.birbank_app.domain.model

data class Contact(
    val id: String,
    val name: String,
    val phone: String
)

enum class PhoneTransferMethod { M10, BIRBANK }