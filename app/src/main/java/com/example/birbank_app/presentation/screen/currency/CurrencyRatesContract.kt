package com.example.birbank_app.presentation.screen.currency

import androidx.annotation.StringRes
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.model.CurrencyInfo

enum class RateTab(@StringRes val titleRes: Int) {
    BRANCHES_AND_ATMS(R.string.tab_branches_and_atms),
    CENTRAL_BANK(R.string.tab_central_bank)
}

enum class ConverterSide {
    FROM,
    TO
}

data class CurrencyOption(
    val code: String,
    val name: String,
    val symbol: String,
    val rateToAzn: Double
)

data class CurrencyRatesUiState(
    val selectedTab: RateTab = RateTab.BRANCHES_AND_ATMS,
    val date: String = "",
    val rates: List<CurrencyInfo> = emptyList(),
    val isExpanded: Boolean = false,
    val availableCurrencies: List<CurrencyOption> = emptyList(),
    val fromCurrency: CurrencyOption = CurrencyOption("AZN", "Azerbaijan Manat", "₼", 1.0),
    val toCurrency: CurrencyOption = CurrencyOption("USD", "US Dollar", "$", 1.70),
    val amountInput: String = "1",
    val convertedResult: String = "0,58",
    val activePickerSide: ConverterSide? = null,
    val ratesState: UiState<Unit> = UiState.Idle
) {
    val isLoading: Boolean get() = ratesState.isLoading
}