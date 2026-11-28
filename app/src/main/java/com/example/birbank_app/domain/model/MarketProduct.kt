package com.example.birbank_app.domain.model

data class MarketProduct(
    val id: String,
    val name: String,
    val imageUrl: String,
    val price: Double,
    val oldPrice: Double?,
    val discountPercent: Int,
    val installmentText: String
)
