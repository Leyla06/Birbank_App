package com.example.birbank_app.domain.model

data class CurrencyRatesResult(
    val date: String,
    val currencies: List<CurrencyInfo>
)

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val unit: Int,
    val centralBankRate: Double,
    val bankBuys: Double,
    val bankSells: Double
) {
    val singleUnitAznRate: Double
        get() = centralBankRate / unit
}