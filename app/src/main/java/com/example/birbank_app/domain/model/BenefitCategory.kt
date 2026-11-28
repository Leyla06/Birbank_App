package com.example.birbank_app.domain.model

enum class BenefitCategoryIcon {
    NEW, SUPERMARKET, RESTAURANTS, ELECTRONICS, BRANDS, HOME, KIDS,
    TRAVEL, HOTELS, PHARMACY, INSURANCE, PETS, SHOPPING, OTHER
}

data class BenefitCategory(
    val id: String,
    val title: String,
    val icon: BenefitCategoryIcon,
    val partnerLogos: List<String>,
    val moreCount: Int,
    val badgeText: String?,
    val featuredImageUrl: String?,
    val featuredColorHex: String?,
    val enabled: Boolean
)

enum class PremiumBrand { VISA, MASTERCARD }
