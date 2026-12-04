package com.example.birbank_app.data.remote.dto

enum class TransferOutcome { SUCCESS, CARD_NOT_FOUND, CURRENCY_MISMATCH, INSUFFICIENT_FUNDS }

data class TransferResponse(
    val outcome: TransferOutcome,
    val transferId: String
)