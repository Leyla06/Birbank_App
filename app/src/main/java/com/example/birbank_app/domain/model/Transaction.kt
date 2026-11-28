package com.example.birbank_app.domain.model

data class Transaction(
    val id: String,
    val title: String,
    val category: TransactionCategory,
    val type: TransactionType,
    val amount: Double?,
    val currency: String,
    val createdAtMillis: Long,
    val iconUrl: String?,
    val cardLast4: String? = null
)