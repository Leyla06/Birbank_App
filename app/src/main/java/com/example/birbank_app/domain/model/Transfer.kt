package com.example.birbank_app.domain.model

enum class TransferCurrency { AZN, USD, EUR }

enum class TransferPurpose {
    DEBT_PAYMENT,
    FAMILY_SUPPORT,
    GIFT,
    RENT,
    OTHER
}

data class Transfer(
    val senderPhone: String,
    val recipient: String,
    val recipientType: TransferType,
    val amountMinor: Long,
    val currency: TransferCurrency,
    val purpose: TransferPurpose,
    val sourceCardId: String,
    val sourceCardLast4: String
)