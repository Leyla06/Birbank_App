package com.example.birbank_app.domain.model

data class BankCard(
    val id: String,
    val name: String,
    val maskedNumber: String,
    val balance: Double,
    val currency: String,
    val design: CardDesign = CardDesign.CASHBACK,
    val receiveTransfersEnabled: Boolean = true,
    val isBlocked: Boolean = false
)
