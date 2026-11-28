package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.BenefitsRemoteDataSource
import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.repository.BenefitsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class BenefitsRepositoryImpl @Inject constructor(
    private val remote: BenefitsRemoteDataSource
) : BenefitsRepository {
    override fun observeBenefits(): Flow<Benefits> = combine(
        remote.observeBanners(),
        remote.observeSpecialOffers(),
        remote.observeCategories(),
        remote.observePremiumOffers(),
        remote.observePopularPartners()
    ) { banners, offers, categories, premium, popular ->
        Benefits(
            banner = banners.firstOrNull()?.toDomain(),
            specialOffers = offers.map { it.toDomain() },
            categories = categories.map { it.toDomain() },
            premiumOffers = premium.map { it.toDomain() },
            popularPartners = popular.map { it.toDomain() }
        )
    }
}