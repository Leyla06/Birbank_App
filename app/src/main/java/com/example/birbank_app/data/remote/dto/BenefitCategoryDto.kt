package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class BenefitCategoryDto(
    @DocumentId val id: String = "",
    val title: String = "",
    val icon: String = "OTHER",
    val partnerLogos: List<String> = emptyList(),
    val moreCount: Int = 0,
    val badgeText: String? = null,
    val featuredImageUrl: String? = null,
    val featuredColor: String? = null,
    val enabled: Boolean = true,
    val order: Int = 0
)