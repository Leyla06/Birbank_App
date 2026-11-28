package com.example.birbank_app.domain.model

data class Benefits(
    val banner: BenefitBanner?,
    val specialOffers: List<SpecialOffer>,
    val categories: List<BenefitCategory>,
    val premiumOffers: List<PremiumOffer>,
    val popularPartners: List<PopularPartner>
) {
    val partnersCount: Int get() = categories.sumOf { it.moreCount }
}