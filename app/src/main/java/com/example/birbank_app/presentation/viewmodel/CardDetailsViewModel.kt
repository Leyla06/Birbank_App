package com.example.birbank_app.presentation.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.usecase.GetCardDetailsUseCase
import com.example.birbank_app.domain.usecase.ObserveCardByIdUseCase
import com.example.birbank_app.domain.usecase.ObserveCardTransactionsUseCase
import com.example.birbank_app.domain.usecase.RenameCardUseCase
import com.example.birbank_app.domain.usecase.SetReceiveTransfersUseCase
import com.example.birbank_app.presentation.navigation.Routes
import com.example.birbank_app.presentation.ui.components.toMonthsUi
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.birbank_app.presentation.ui.components.TransactionMonthUi

data class CardDetailsUiState(
    val isCardLoading: Boolean = true,
    val card: BankCard? = null,
    val hasError: Boolean = false,
    val isTransactionsLoading: Boolean = true,
    val months: List<TransactionMonthUi> = emptyList(),
    val isFlipped: Boolean = false,
    val isBalanceHidden: Boolean = false,
    val details: CardDetails? = null,
    val isCvvVisible: Boolean = false,
    val showRenameDialog: Boolean = false
)

sealed interface CardDetailsEvent {
    data class ShowMessage(@StringRes val message: Int) : CardDetailsEvent
}

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCard: ObserveCardByIdUseCase,
    private val observeTransactions: ObserveCardTransactionsUseCase,
    private val getCardDetails: GetCardDetailsUseCase,
    private val renameCard: RenameCardUseCase,
    private val setReceiveTransfers: SetReceiveTransfersUseCase
) : ViewModel() {

    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    private val cardId: String = savedStateHandle.get<String>(Routes.ARG_CARD_ID).orEmpty()

    private val _uiState = MutableStateFlow(CardDetailsUiState())
    val uiState: StateFlow<CardDetailsUiState> = _uiState.asStateFlow()

    private val _events = Channel<CardDetailsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var detailsJob: Job? = null
    private var cvvJob: Job? = null

    init {
        collectCard()
        collectTransactions()
    }

    private fun collectCard() {
        viewModelScope.launch {
            observeCard(phoneNumber, cardId)
                .catch { _uiState.update { it.copy(isCardLoading = false, hasError = true) } }
                .collect { card ->
                    _uiState.update {
                        it.copy(isCardLoading = false, card = card, hasError = card == null)
                    }
                }
        }
    }

    private fun collectTransactions() {
        viewModelScope.launch {
            observeTransactions(phoneNumber, cardId)
                .map { it.toMonthsUi() }
                .catch { _uiState.update { it.copy(isTransactionsLoading = false) } }
                .collect { months ->
                    _uiState.update { it.copy(isTransactionsLoading = false, months = months) }
                }
        }
    }

    fun onCardClick() {
        val flipped = !_uiState.value.isFlipped
        cvvJob?.cancel()
        _uiState.update { it.copy(isFlipped = flipped, isCvvVisible = false) }
        if (flipped && _uiState.value.details == null) loadDetails()
    }

    private fun loadDetails() {
        if (detailsJob?.isActive == true) return
        detailsJob = viewModelScope.launch {
            runCatching { getCardDetails(phoneNumber, cardId) }
                .onSuccess { details -> _uiState.update { it.copy(details = details) } }
                .onFailure { _events.send(CardDetailsEvent.ShowMessage(R.string.details_load_error)) }
        }
    }

    fun onToggleBalance() {
        _uiState.update { it.copy(isBalanceHidden = !it.isBalanceHidden) }
    }

    fun onToggleCvv() {
        val show = !_uiState.value.isCvvVisible
        cvvJob?.cancel()
        _uiState.update { it.copy(isCvvVisible = show) }
        if (show) {
            cvvJob = viewModelScope.launch {
                delay(CVV_VISIBLE_MS)
                _uiState.update { it.copy(isCvvVisible = false) }
            }
        }
    }

    fun onRenameClick() = _uiState.update { it.copy(showRenameDialog = true) }

    fun onRenameDismiss() = _uiState.update { it.copy(showRenameDialog = false) }

    fun onRenameConfirm(name: String) {
        val trimmed = name.trim()
        val current = _uiState.value.card?.name
        _uiState.update { it.copy(showRenameDialog = false) }
        if (trimmed.isEmpty() || trimmed == current) return
        viewModelScope.launch {
            runCatching { renameCard(phoneNumber, cardId, trimmed) }
                .onFailure { _events.send(CardDetailsEvent.ShowMessage(R.string.update_error)) }
        }
    }

    fun onReceiveTransfersChange(enabled: Boolean) {
        viewModelScope.launch {
            runCatching { setReceiveTransfers(phoneNumber, cardId, enabled) }
                .onFailure { _events.send(CardDetailsEvent.ShowMessage(R.string.update_error)) }
        }
    }

    private companion object {
        const val CVV_VISIBLE_MS = 10_000L
    }
}