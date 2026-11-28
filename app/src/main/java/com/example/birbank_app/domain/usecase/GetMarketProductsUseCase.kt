package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.repository.HomeRepository
import javax.inject.Inject

class GetMarketProductsUseCase @Inject constructor(private val repository: HomeRepository) {
    suspend operator fun invoke(): List<MarketProduct> = repository.getMarketProducts()
}