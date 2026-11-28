package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.Benefits
import kotlinx.coroutines.flow.Flow

interface BenefitsRepository {
    fun observeBenefits(): Flow<Benefits>
}