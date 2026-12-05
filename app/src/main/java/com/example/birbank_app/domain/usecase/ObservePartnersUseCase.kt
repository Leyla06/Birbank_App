package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.PartnersCatalog
import com.example.birbank_app.domain.repository.PartnersRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePartnersUseCase @Inject constructor(private val repository: PartnersRepository) {
    operator fun invoke(): Flow<PartnersCatalog> = repository.observeCatalog()
}