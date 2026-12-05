package com.example.birbank_app.data.mapper

import com.example.birbank_app.data.remote.dto.BenefitBannerDto
import com.example.birbank_app.data.remote.dto.BenefitCategoryDto
import com.example.birbank_app.data.remote.dto.PopularPartnerDto
import com.example.birbank_app.data.remote.dto.PremiumOfferDto
import com.example.birbank_app.data.remote.dto.SpecialOfferDto
import com.example.birbank_app.domain.model.BenefitBanner
import com.example.birbank_app.domain.model.BenefitCategory
import com.example.birbank_app.domain.model.BenefitCategoryIcon
import com.example.birbank_app.domain.model.PopularPartner
import com.example.birbank_app.domain.model.PremiumBrand
import com.example.birbank_app.domain.model.PremiumOffer
import com.example.birbank_app.domain.model.SpecialOffer
import com.example.birbank_app.data.remote.dto.PartnerDto
import com.example.birbank_app.domain.model.Partner

fun BenefitBannerDto.toDomain() = BenefitBanner(
    id = id,
    title = title,
    buttonText = buttonText,
    imageUrl = imageUrl,
    colorStartHex = colorStart
)

fun SpecialOfferDto.toDomain() = SpecialOffer(
    id = id,
    name = name,
    logoUrl = logoUrl,
    cashbackText = cashbackText,
    backgroundHex = backgroundColor
)

fun BenefitCategoryDto.toDomain() = BenefitCategory(
    id = id,
    title = title,
    icon = BenefitCategoryIcon.entries.firstOrNull { it.name == icon } ?: BenefitCategoryIcon.OTHER,
    partnerLogos = partnerLogos,
    moreCount = moreCount,
    badgeText = badgeText?.takeIf { it.isNotBlank() },
    featuredImageUrl = featuredImageUrl?.takeIf { it.isNotBlank() },
    featuredColorHex = featuredColor?.takeIf { it.isNotBlank() },
    enabled = enabled
)

fun PremiumOfferDto.toDomain() = PremiumOffer(
    id = id,
    title = title,
    brand = PremiumBrand.entries.firstOrNull { it.name == brand } ?: PremiumBrand.VISA,
    colorStartHex = colorStart,
    colorEndHex = colorEnd
)

fun PopularPartnerDto.toDomain() = PopularPartner(
    id = id,
    name = name,
    logoUrl = logoUrl
)

fun PartnerDto.toDomain() = Partner(
    id = id,
    name = name,
    logoUrl = logoUrl,
    categories = categories.mapNotNull { raw -> BenefitCategoryIcon.entries.firstOrNull { it.name == raw } },
    cashbackText = cashbackText?.takeIf { it.isNotBlank() },
    installmentMonths = installmentMonths,
    hasBarcode = hasBarcode
)