package com.example.birbank_app.presentation.screen.home

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.Loan
import com.example.birbank_app.domain.model.MarketProduct
import com.example.birbank_app.domain.model.MobileNumber
import com.example.birbank_app.domain.repository.CardRepository
import com.example.birbank_app.domain.repository.HomeRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class HomeUiState(
    val cards: UiState<List<BankCard>> = UiState.Loading,
    val loans: UiState<List<Loan>> = UiState.Loading,
    val mobileNumbers: UiState<List<MobileNumber>> = UiState.Loading,
    val products: UiState<List<MarketProduct>> = UiState.Loading
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    homeRepository: HomeRepository,
    cardRepository: CardRepository
) : BaseViewModel<HomeUiState>(HomeUiState()) {
    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        cardRepository.observeCards(phone)
            .collectUiState(R.string.home_load_error) { copy(cards = it) }
        homeRepository.observeLoans(phone)
            .collectUiState(R.string.home_load_error) { copy(loans = it) }
        homeRepository.observeMobileNumbers(phone)
            .collectUiState(R.string.home_load_error) { copy(mobileNumbers = it) }
        execute(R.string.home_load_error, reduce = { copy(products = it) }) {
            homeRepository.getMarketProducts()
        }
    }
}