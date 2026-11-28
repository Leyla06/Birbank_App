package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class MarketProductDto (
    @DocumentId val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val price: Double = 0.0,
    val oldPrice: Double? = null,
    val installmentText: String = ""
)