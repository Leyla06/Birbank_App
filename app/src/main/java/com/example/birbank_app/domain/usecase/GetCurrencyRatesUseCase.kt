package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.CurrencyRatesResult
import com.example.birbank_app.domain.repository.CurrencyRepository
import javax.inject.Inject

class GetCurrencyRatesUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(): Result<CurrencyRatesResult> {
        return repository.getCurrencyRates()
    }
}