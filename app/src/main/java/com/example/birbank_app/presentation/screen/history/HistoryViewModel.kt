package com.example.birbank_app.presentation.screen.history

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.model.TransactionType
import com.example.birbank_app.domain.usecase.ObserveHistoryUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.components.TransactionMonthUi
import com.example.birbank_app.presentation.components.toMonthsUi
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class HistoryUiState(
    val transactions: UiState<List<Transaction>> = UiState.Loading,
    val typeFilter: HistoryTypeFilter = HistoryTypeFilter.ALL,
    val cardFilter: String? = null
) {
    val isLoading: Boolean get() = transactions is UiState.Loading
    val hasError: Boolean get() = transactions is UiState.Error

    private val all: List<Transaction> get() = transactions.dataOrNull.orEmpty()

    val cardOptions: List<String>
        get() = all.mapNotNull { it.cardLast4 }.distinct().sorted()

    val months: List<TransactionMonthUi>
        get() = all.filter { it.matches(typeFilter, cardFilter) }.toMonthsUi()
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeHistory: ObserveHistoryUseCase
) : BaseViewModel<HistoryUiState>(HistoryUiState()) {
    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        observeHistory(phone)
            .collectUiState(R.string.history_load_error) { copy(transactions = it) }
    }

    fun onTypeSelected(filter: HistoryTypeFilter) {
        updateState { it.copy(typeFilter = filter) }
    }

    fun onCardSelected(last4: String?) {
        updateState { it.copy(cardFilter = last4) }
    }
}

private fun Transaction.matches(type: HistoryTypeFilter, card: String?): Boolean {
    val typeOk = when (type) {
        HistoryTypeFilter.ALL -> true
        HistoryTypeFilter.INCOME -> this.type == TransactionType.INCOME
        HistoryTypeFilter.EXPENSE -> this.type == TransactionType.EXPENSE
    }
    return typeOk && (card == null || cardLast4 == card)
}