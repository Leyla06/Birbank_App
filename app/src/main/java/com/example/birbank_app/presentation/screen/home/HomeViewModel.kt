package com.example.birbank_app.presentation.screen.home

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.EdvAccount
import com.example.birbank_app.domain.model.EdvReceipt
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import com.example.birbank_app.domain.usecase.GetMarketProductsUseCase
import com.example.birbank_app.domain.usecase.ObserveMobileNumbersUseCase
import com.example.birbank_app.domain.usecase.ObserveCardsUseCase
import com.example.birbank_app.domain.usecase.ObserveEdvAccountUseCase
import com.example.birbank_app.domain.usecase.ObserveEdvReceiptsUseCase
import com.example.birbank_app.domain.usecase.ObserveLoansUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class HomeUiState(
    val cards: UiState<List<BankCard>> = UiState.Loading,
    val loans: UiState<List<Loan>> = UiState.Loading,
    val mobileNumbers: UiState<List<MobileNumber>> = UiState.Loading,
    val products: UiState<List<MarketProduct>> = UiState.Loading,
    val edv: UiState<EdvAccount> = UiState.Loading,
    val edvReceipts: UiState<List<EdvReceipt>> = UiState.Loading
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCards: ObserveCardsUseCase,
    observeLoans: ObserveLoansUseCase,
    observeMobileNumbers: ObserveMobileNumbersUseCase,
    getMarketProducts: GetMarketProductsUseCase,
    observeEdvAccount: ObserveEdvAccountUseCase,
    observeEdvReceipts: ObserveEdvReceiptsUseCase
) : BaseViewModel<HomeUiState>(HomeUiState()) {
    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        observeCards(phone).collectUiState(R.string.home_load_error) { copy(cards = it) }
        observeLoans(phone).collectUiState(R.string.home_load_error) { copy(loans = it) }
        observeMobileNumbers(phone).collectUiState(R.string.home_load_error) { copy(mobileNumbers = it) }
        observeEdvAccount(phone).collectUiState(R.string.home_load_error) { copy(edv = it) }
        observeEdvReceipts(phone).collectUiState(R.string.home_load_error) { copy(edvReceipts = it) }
        execute(R.string.home_load_error, reduce = { copy(products = it) }) { getMarketProducts() }
    }
}