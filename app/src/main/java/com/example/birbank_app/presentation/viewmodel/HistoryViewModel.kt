package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.model.Transaction
import com.example.birbank_app.domain.model.TransactionType
import com.example.birbank_app.domain.usecase.ObserveHistoryUseCase
import com.example.birbank_app.presentation.ui.components.HistoryTypeFilter
import com.example.birbank_app.presentation.ui.components.TransactionMonthUi
import com.example.birbank_app.presentation.navigation.Routes
import com.example.birbank_app.presentation.ui.components.toMonthsUi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val typeFilter: HistoryTypeFilter = HistoryTypeFilter.ALL,
    val cardFilter: String? = null,
    val cardOptions: List<String> = emptyList(),
    val months: List<TransactionMonthUi> = emptyList()
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeHistory: ObserveHistoryUseCase
) : ViewModel() {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()

    private val transactions = MutableStateFlow<List<Transaction>?>(null)
    private val hasError = MutableStateFlow(false)
    private val typeFilter = MutableStateFlow(HistoryTypeFilter.ALL)
    private val cardFilter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HistoryUiState> =
        combine(transactions, hasError, typeFilter, cardFilter) { list, error, type, card ->
            if (list == null) {
                HistoryUiState(
                    isLoading = !error,
                    hasError = error,
                    typeFilter = type,
                    cardFilter = card
                )
            } else {
                HistoryUiState(
                    isLoading = false,
                    hasError = error,
                    typeFilter = type,
                    cardFilter = card,
                    cardOptions = list.mapNotNull { it.cardLast4 }.distinct().sorted(),
                    months = list.filter { it.matches(type, card) }.toMonthsUi()
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState()
        )

    init {
        viewModelScope.launch {
            observeHistory(phoneNumber)
                .catch { hasError.value = true }
                .collect { transactions.value = it }
        }
    }

    fun onTypeSelected(filter: HistoryTypeFilter) {
        typeFilter.value = filter
    }

    fun onCardSelected(last4: String?) {
        cardFilter.value = last4
    }

    private fun Transaction.matches(type: HistoryTypeFilter, card: String?): Boolean {
        val typeOk = when (type) {
            HistoryTypeFilter.ALL -> true
            HistoryTypeFilter.INCOME -> this.type == TransactionType.INCOME
            HistoryTypeFilter.EXPENSE -> this.type == TransactionType.EXPENSE
        }
        return typeOk && (card == null || cardLast4 == card)
    }
}