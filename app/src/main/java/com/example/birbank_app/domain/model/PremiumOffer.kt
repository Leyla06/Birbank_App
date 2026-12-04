package com.example.birbank_app.domain.model

data class PremiumOffer(
    val id: String,
    val title: String,
    val brand: PremiumBrand,
    val colorStartHex: String,
    val colorEndHex: String
)
enum class PremiumBrand { VISA, MASTERCARD }
