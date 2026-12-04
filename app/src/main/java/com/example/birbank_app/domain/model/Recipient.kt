package com.example.birbank_app.domain.model


data class Recipient(
    val id: String,
    val name: String?,
    val target: String,
    val type: TransferType
)