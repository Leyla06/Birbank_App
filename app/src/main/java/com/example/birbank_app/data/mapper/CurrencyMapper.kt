package com.example.birbank_app.data.mapper

import com.example.birbank_app.data.remote.dto.CurrencyRatesDto
import com.example.birbank_app.domain.model.CurrencyInfo
import com.example.birbank_app.domain.model.CurrencyRatesResult
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class CurrencyMeta(
    val code: String,
    val name: String,
    val symbol: String,
    val unit: Int = 1
)
private val supportedCurrencies = listOf(
    CurrencyMeta("USD", "US Dollar", "$"),
    CurrencyMeta("EUR", "Euro", "€"),
    CurrencyMeta("GBP", "British Pound Sterling", "£"),
    CurrencyMeta("RUB", "Russian Ruble", "₽", unit = 100),
    CurrencyMeta("CHF", "Swiss Franc", "₣"),
    CurrencyMeta("TRY", "Turkish Lira", "₺"),
    CurrencyMeta("AED", "U.A.E. Dirham", "د.إ"),
    CurrencyMeta("CNY", "Chinese Yuan", "¥")
)
fun CurrencyRatesDto.toDomain(): CurrencyRatesResult {
    val formattedDate = runCatching {
        LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }.getOrDefault(date)
    val list = supportedCurrencies.mapNotNull { meta ->
        val rateFromAzn = azn[meta.code.lowercase(Locale.ROOT)] ?: return@mapNotNull null
        if (rateFromAzn == 0.0) return@mapNotNull null
        val centralBankRate = (1.0 / rateFromAzn) * meta.unit
        val bankBuys = centralBankRate * 0.994
        val bankSells = centralBankRate * 1.006
        CurrencyInfo(
            code = meta.code,
            name = meta.name,
            symbol = meta.symbol,
            unit = meta.unit,
            centralBankRate = centralBankRate,
            bankBuys = bankBuys,
            bankSells = bankSells
        )
    }
    return CurrencyRatesResult(
        date = formattedDate,
        currencies = list
    )
}