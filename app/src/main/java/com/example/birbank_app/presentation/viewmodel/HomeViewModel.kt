package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import com.example.birbank_app.domain.usecase.GetMarketProductsUseCase
import com.example.birbank_app.domain.usecase.ObserveCardsUseCase
import com.example.birbank_app.domain.usecase.ObserveLoansUseCase
import com.example.birbank_app.domain.usecase.ObserveMobileNumbersUseCase
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isCardsLoading: Boolean = true,
    val cards: List<BankCard> = emptyList(),
    val loans: List<Loan> = emptyList(),
    val mobileNumbers: List<MobileNumber> = emptyList(),
    val isProductsLoading: Boolean = true,
    val products: List<MarketProduct> = emptyList(),
    val hasError: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCards: ObserveCardsUseCase,
    private val observeLoans: ObserveLoansUseCase,
    private val observeMobileNumbers: ObserveMobileNumbersUseCase,
    private val getMarketProducts: GetMarketProductsUseCase
) : ViewModel() {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    init {
        collectCards()
        collectLoans()
        collectMobileNumbers()
        loadProducts()
    }
    private fun collectCards() {
        viewModelScope.launch {
            observeCards(phoneNumber)
                .catch { _uiState.update { it.copy(isCardsLoading = false, hasError = true) } }
                .collect { cards ->
                    _uiState.update {
                        it.copy(isCardsLoading = false, cards = cards, hasError = false)
                    }
                }
        }
    }
    private fun collectLoans() {
        viewModelScope.launch {
            observeLoans(phoneNumber)
                .catch {  }
                .collect { loans -> _uiState.update { it.copy(loans = loans) } }
        }
    }
    private fun collectMobileNumbers() {
        viewModelScope.launch {
            observeMobileNumbers(phoneNumber)
                .catch { }
                .collect { numbers -> _uiState.update { it.copy(mobileNumbers = numbers) } }
        }
    }
    private fun loadProducts() {
        viewModelScope.launch {
            runCatching { getMarketProducts() }
                .onSuccess { products ->
                    _uiState.update { it.copy(isProductsLoading = false, products = products) }
                }
                .onFailure { _uiState.update { it.copy(isProductsLoading = false) } }
        }
    }
}