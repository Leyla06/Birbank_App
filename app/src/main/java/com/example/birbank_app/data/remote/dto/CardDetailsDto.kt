package com.example.birbank_app.data.remote.dto

data class CardDetailsDto(
    val number: String = "",
    val expiry: String = "",
    val cvv: String = ""
)