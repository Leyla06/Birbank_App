package com.example.birbank_app.presentation.utils

import com.example.birbank_app.domain.model.BenefitBanner
import com.example.birbank_app.domain.model.BenefitCategory
import com.example.birbank_app.domain.model.BenefitCategoryIcon
import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.model.PopularPartner
import com.example.birbank_app.domain.model.PremiumBrand
import com.example.birbank_app.domain.model.PremiumOffer
import com.example.birbank_app.domain.model.SpecialOffer

fun sampleBenefits() = Benefits(
    banner = BenefitBanner("b1", "Banner", "Ətraflı", "", "#C9D3FF"),
    specialOffers = listOf(SpecialOffer("s1", "Bravo", "", "1%", "#6CC24A")),
    categories = listOf(
        BenefitCategory("c1", "Supermarket", BenefitCategoryIcon.SUPERMARKET, emptyList(), 88, null, null, null, true),
        BenefitCategory("c2", "Yeni", BenefitCategoryIcon.NEW, emptyList(), 109, null, null, null, true)
    ),
    premiumOffers = listOf(PremiumOffer("p1", "Visa təklifləri", PremiumBrand.VISA, "#3B5BDB", "#6C8CFF")),
    popularPartners = listOf(PopularPartner("pp1", "Avis", ""))
)