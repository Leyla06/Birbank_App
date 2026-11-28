package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId
import com.google.firebase.Timestamp

data class TransactionDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "OTHER",
    val type: String = "EXPENSE",
    val amount: Any = 0.0,
    val currency: String = "AZN",
    val createdAt: Timestamp? = null,
    val iconUrl: String? = null
)