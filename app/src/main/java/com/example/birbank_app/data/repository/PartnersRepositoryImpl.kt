package com.example.birbank_app.data.repository

import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.dataSource.BenefitsRemoteDataSource
import com.example.birbank_app.domain.model.PartnersCatalog
import com.example.birbank_app.domain.repository.PartnersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class PartnersRepositoryImpl @Inject constructor(
    private val remote: BenefitsRemoteDataSource
) : PartnersRepository {
    override fun observeCatalog(): Flow<PartnersCatalog> = combine(
        remote.observeCategories(),
        remote.observePartners()
    ) { categories, partners ->
        PartnersCatalog(
            categories = categories.map { it.toDomain() },
            partners = partners.map { it.toDomain() }
        )
    }
}