package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class SpecialOfferDto(
    @DocumentId val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val cashbackText: String = "",
    val backgroundColor: String = "",
    val order: Int = 0
)