package com.example.birbank_app.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class RecipientDto(
    @DocumentId val id: String = "",
    val name: String? = null,
    val target: String = "",
    val type: String = "TO_CARD",
    val lastUsedAt: Timestamp? = null
)