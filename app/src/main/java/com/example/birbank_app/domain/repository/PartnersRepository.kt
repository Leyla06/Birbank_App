package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.PartnersCatalog
import kotlinx.coroutines.flow.Flow

interface PartnersRepository {
    fun observeCatalog(): Flow<PartnersCatalog>
}