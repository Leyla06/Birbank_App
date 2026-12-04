package com.example.birbank_app.data.repository

import com.example.birbank_app.core.suspendRunCatching
import com.example.birbank_app.data.mapper.toDomain
import com.example.birbank_app.data.remote.api.CurrencyApiService
import com.example.birbank_app.domain.model.CurrencyRatesResult
import com.example.birbank_app.domain.repository.CurrencyRepository
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(
    private val apiService: CurrencyApiService
) : CurrencyRepository {
    override suspend fun getCurrencyRates(): Result<CurrencyRatesResult> {
        return suspendRunCatching {
            apiService.getAznRates().toDomain()
        }
    }
}