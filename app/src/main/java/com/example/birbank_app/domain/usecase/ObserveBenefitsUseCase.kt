package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.repository.BenefitsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBenefitsUseCase @Inject constructor(private val repository: BenefitsRepository) {
    operator fun invoke(): Flow<Benefits> = repository.observeBenefits()
}