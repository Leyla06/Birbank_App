package com.example.birbank_app.presentation.screen.currency

import com.example.birbank_app.R
import com.example.birbank_app.domain.usecase.GetCurrencyRatesUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CurrencyRatesViewModel @Inject constructor(
    private val getCurrencyRatesUseCase: GetCurrencyRatesUseCase
) : BaseViewModel<CurrencyRatesUiState>(CurrencyRatesUiState()) {
    init {
        loadRates()
    }
    fun loadRates() {
        execute(
            errorMessage = R.string.generic_error,
            reduce = { copy(ratesState = it) }
        ) {
            val result = getCurrencyRatesUseCase().getOrThrow()
            val aznOption = CurrencyOption("AZN", "Azerbaijan Manat", "₼", 1.0)
            val options = listOf(aznOption) + result.currencies.map { info ->
                CurrencyOption(
                    code = info.code,
                    name = info.name,
                    symbol = info.symbol,
                    rateToAzn = info.singleUnitAznRate
                )
            }
            val defaultTo = options.find { it.code == "USD" } ?: options.first()
            updateState { state ->
                val updated = state.copy(
                    date = result.date,
                    rates = result.currencies,
                    availableCurrencies = options,
                    fromCurrency = aznOption,
                    toCurrency = defaultTo
                )
                updated.copy(convertedResult = calculate(updated))
            }
        }
    }
    fun onTabSelected(tab: RateTab) {
        updateState { it.copy(selectedTab = tab) }
    }
    fun onToggleSeeAll() {
        updateState { it.copy(isExpanded = !it.isExpanded) }
    }
    fun onAmountChanged(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '.' || it == ',' }
        val normalized = cleaned.replace(',', '.')
        if (normalized.count { it == '.' } > 1) return
        if (normalized.isEmpty() || normalized.toDoubleOrNull() != null) {
            updateState { state ->
                val updated = state.copy(amountInput = cleaned)
                updated.copy(convertedResult = calculate(updated))
            }
        }
    }
    fun onSwapCurrencies() {
        updateState { state ->
            val updated = state.copy(
                fromCurrency = state.toCurrency,
                toCurrency = state.fromCurrency
            )
            updated.copy(convertedResult = calculate(updated))
        }
    }
    fun onOpenCurrencyPicker(side: ConverterSide) {
        updateState { it.copy(activePickerSide = side) }
    }
    fun onDismissCurrencyPicker() {
        updateState { it.copy(activePickerSide = null) }
    }
    fun onCurrencySelected(selected: CurrencyOption) {
        updateState { state ->
            val updated = when (state.activePickerSide) {
                ConverterSide.FROM -> state.copy(fromCurrency = selected, activePickerSide = null)
                ConverterSide.TO -> state.copy(toCurrency = selected, activePickerSide = null)
                null -> state
            }
            updated.copy(convertedResult = calculate(updated))
        }
    }
    private fun calculate(state: CurrencyRatesUiState): String {
        val amount = state.amountInput.replace(',', '.').toDoubleOrNull() ?: return "0,00"
        if (state.toCurrency.rateToAzn == 0.0) return "0,00"
        val converted = (amount * state.fromCurrency.rateToAzn) / state.toCurrency.rateToAzn
        return String.format(Locale("az"), "%.2f", converted)
    }
}