package com.example.birbank_app.domain.model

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
