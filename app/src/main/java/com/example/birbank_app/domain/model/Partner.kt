package com.example.birbank_app.domain.model

data class Partner(
    val id: String,
    val name: String,
    val logoUrl: String,
    val categories: List<BenefitCategoryIcon>,
    val cashbackText: String?,
    val installmentMonths: Int,
    val hasBarcode: Boolean
)

data class PartnersCatalog(
    val categories: List<BenefitCategory>,
    val partners: List<Partner>
)