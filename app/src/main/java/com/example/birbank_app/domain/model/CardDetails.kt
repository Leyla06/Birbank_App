package com.example.birbank_app.domain.model

data class CardDetails(
    val number: String,
    val expiry: String,
    val cvv: String
)