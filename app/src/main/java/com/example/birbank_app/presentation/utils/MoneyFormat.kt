package com.example.birbank_app.presentation.utils

import java.util.Locale

private val AzLocale: Locale = Locale.forLanguageTag("az")

fun Double.formatMoney(currency: String = "AZN"): String {
    val symbol = if (currency.equals("AZN", ignoreCase = true)) "₼" else currency
    return String.format(AzLocale, "%.2f %s", this, symbol)
}