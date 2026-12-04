package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.CurrencyRatesResult

interface CurrencyRepository {
    suspend fun getCurrencyRates(): Result<CurrencyRatesResult>
}