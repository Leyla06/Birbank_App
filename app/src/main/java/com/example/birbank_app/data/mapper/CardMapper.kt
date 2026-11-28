package com.example.birbank_app.data.mapper

import com.example.birbank_app.data.remote.dto.CardDetailsDto
import com.example.birbank_app.data.remote.dto.TransactionDto
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.model.TransactionCategory
import com.example.birbank_app.domain.model.TransactionType

fun CardDetailsDto.toDomain() = CardDetails(
    number = number,
    expiry = expiry,
    cvv = cvv
)

fun TransactionDto.toDomain(cardLast4: String? = null) = Transaction(
    id = id,
    title = title,
    category = TransactionCategory.entries.firstOrNull { it.name == category }
        ?: TransactionCategory.OTHER,
    type = TransactionType.entries.firstOrNull { it.name == type } ?: TransactionType.EXPENSE,
    amount = when(val a = amount) {
        is Number -> a.toDouble()
        is String -> a.toDoubleOrNull() ?: 0.0
        else -> 0.0
    },
    currency = currency,
    createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    iconUrl = iconUrl?.takeIf { it.isNotBlank() },
    cardLast4 = cardLast4
)