package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class BankCardDto(
    @DocumentId val id: String = "",
    val name: String = "",
    val maskedNumber: String = "",
    val balance: Double = 0.0,
    val currency: String = "AZN",
    val design: String = "CASHBACK",
    val receiveTransfersEnabled: Boolean = true
)