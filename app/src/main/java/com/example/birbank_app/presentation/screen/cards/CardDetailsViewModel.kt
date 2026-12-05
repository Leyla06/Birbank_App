package com.example.birbank_app.presentation.screen.cards

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardDetails
import com.example.birbank_app.domain.usecase.GetCardDetailsUseCase
import com.example.birbank_app.domain.usecase.ObserveCardByIdUseCase
import com.example.birbank_app.domain.usecase.ObserveCardTransactionsUseCase
import com.example.birbank_app.domain.usecase.RenameCardUseCase
import com.example.birbank_app.domain.usecase.SetCardBlockedUseCase
import com.example.birbank_app.domain.usecase.SetReceiveTransfersUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.components.TransactionMonthUi
import com.example.birbank_app.presentation.components.toMonthsUi
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardDetailsUiState(
    val card: UiState<BankCard> = UiState.Loading,
    val transactions: UiState<List<TransactionMonthUi>> = UiState.Loading,
    val details: CardDetails? = null,
    val isFlipped: Boolean = false,
    val isBalanceHidden: Boolean = false,
    val isCvvVisible: Boolean = false,
    val showRenameDialog: Boolean = false,
    val showBlockSheet: Boolean = false,
    val isBlockUpdating: Boolean = false,
    val action: UiState<Unit> = UiState.Idle
)

@HiltViewModel
class CardDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCard: ObserveCardByIdUseCase,
    observeCardTransactions: ObserveCardTransactionsUseCase,
    private val getCardDetails: GetCardDetailsUseCase,
    private val renameCard: RenameCardUseCase,
    private val setReceiveTransfers: SetReceiveTransfersUseCase,
    private val setCardBlocked: SetCardBlockedUseCase
) : BaseViewModel<CardDetailsUiState>(CardDetailsUiState()) {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    private val cardId: String = savedStateHandle.get<String>(Routes.ARG_CARD_ID).orEmpty()
    private var detailsJob: Job? = null
    private var cvvJob: Job? = null
    init {
        observeCard(phoneNumber, cardId)
            .map { card -> card ?: throw NoSuchElementException("Card not found") }
            .collectUiState(R.string.card_load_error) { copy(card = it) }
        observeCardTransactions(phoneNumber, cardId)
            .map { it.toMonthsUi() }
            .collectUiState(R.string.history_load_error) { copy(transactions = it) }
    }
    fun onCardClick() {
        val flipped = !currentState.isFlipped
        cvvJob?.cancel()
        updateState { it.copy(isFlipped = flipped, isCvvVisible = false) }
        if (flipped && currentState.details == null) loadDetails()
    }
    fun onToggleBalance() {
        updateState { it.copy(isBalanceHidden = !it.isBalanceHidden) }
    }
    fun onToggleCvv() {
        val show = !currentState.isCvvVisible
        cvvJob?.cancel()
        updateState { it.copy(isCvvVisible = show) }
        if (show) {
            cvvJob = viewModelScope.launch {
                delay(CVV_VISIBLE_MS)
                updateState { it.copy(isCvvVisible = false) }
            }
        }
    }
    fun onRenameClick() = updateState { it.copy(showRenameDialog = true) }
    fun onRenameDismiss() = updateState { it.copy(showRenameDialog = false) }
    fun onRenameConfirm(name: String) {
        val trimmed = name.trim()
        val current = currentState.card.dataOrNull?.name
        updateState { it.copy(showRenameDialog = false) }
        if (trimmed.isEmpty() || trimmed == current) return
        launchSafe(onError = { showError(R.string.update_error) }) {
            renameCard(phoneNumber, cardId, trimmed)
        }
    }
    fun onReceiveTransfersChange(enabled: Boolean) {
        launchSafe(onError = { showError(R.string.update_error) }) {
            setReceiveTransfers(phoneNumber, cardId, enabled)
        }
    }
    fun onActionConsumed() {
        updateState { it.copy(action = UiState.Idle) }
    }
    private fun loadDetails() {
        if (detailsJob?.isActive == true) return
        detailsJob = launchSafe(onError = { showError(R.string.details_load_error) }) {
            val details = getCardDetails(phoneNumber, cardId)
            updateState { it.copy(details = details) }
        }
    }
    private fun showError(message: Int) {
        updateState { it.copy(action = UiState.Error(message)) }
    }
    private companion object {
        const val CVV_VISIBLE_MS = 10_000L
    }
    fun onBlockClick() = updateState { it.copy(showBlockSheet = true) }

    fun onBlockDismiss() {
        if (!currentState.isBlockUpdating) {
            updateState { it.copy(showBlockSheet = false) }
        }
    }

    fun onBlockConfirm() {
        val currentCard = currentState.card.dataOrNull ?: return
        val newBlockStatus = !currentCard.isBlocked
        updateState { it.copy(isBlockUpdating = true) }
        launchSafe(
            onError = {
                updateState { it.copy(isBlockUpdating = false) }
                showError(R.string.update_error)
            }
        ) {
            setCardBlocked(phoneNumber, cardId, newBlockStatus)
            updateState {
                it.copy(
                    showBlockSheet = false,
                    isBlockUpdating = false
                )
            }
        }
    }
}