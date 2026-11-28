package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class PremiumOfferDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val brand: String = "VISA",
    val colorStart: String = "",
    val colorEnd: String = "",
    val order: Int = 0
)