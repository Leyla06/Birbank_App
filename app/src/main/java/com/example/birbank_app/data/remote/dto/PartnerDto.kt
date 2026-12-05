package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class PartnerDto(
    @DocumentId val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val categories: List<String> = emptyList(),
    val cashbackText: String? = null,
    val installmentMonths: Int = 0,
    val hasBarcode: Boolean = true,
    val order: Int = 0
)