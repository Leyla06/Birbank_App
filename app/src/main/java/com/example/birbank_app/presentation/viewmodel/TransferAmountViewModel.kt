package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardNotFoundException
import com.example.birbank_app.domain.model.CurrencyMismatchException
import com.example.birbank_app.domain.model.InsufficientFundsException
import com.example.birbank_app.domain.model.Transfer
import com.example.birbank_app.domain.model.TransferCurrency
import com.example.birbank_app.domain.model.TransferPurpose
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.domain.usecase.CreateTransferUseCase
import com.example.birbank_app.domain.usecase.ObserveCardsUseCase
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject
import kotlin.collections.firstOrNull

enum class TransferError { INSUFFICIENT_FUNDS, CARD_NOT_FOUND, CURRENCY_MISMATCH, UNKNOWN }

data class TransferAmountUiState(
    val target: String,
    val transferType: TransferType,
    val cards: List<BankCard> = emptyList(),
    val selectedCardId: String? = null,
    val amountText: String = "",
    val currency: TransferCurrency = TransferCurrency.AZN,
    val purpose: TransferPurpose = TransferPurpose.DEBT_PAYMENT,
    val isSaving: Boolean = false,
    val error: TransferError? = null,
    val savedTransferId: String? = null
) {
    val sourceCard: BankCard?
        get() = cards.firstOrNull { it.id == selectedCardId } ?: cards.firstOrNull()
    val amountMinor: Long
        get() = amountText.toBigDecimalOrNull()?.movePointRight(2)?.toLong() ?: 0L
    val currencyMismatch: Boolean
        get() {
            val card = sourceCard ?: return false
            return !card.currency.equals(currency.name, ignoreCase = true)
        }
    val insufficientFunds: Boolean
        get() {
            val card = sourceCard ?: return false
            return !currencyMismatch && amountMinor > Math.round(card.balance * 100)
        }

    val canContinue: Boolean
        get() = sourceCard != null && amountMinor > 0 &&
                !currencyMismatch && !insufficientFunds && !isSaving
}

@HiltViewModel
class TransferAmountViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCards: ObserveCardsUseCase,
    private val createTransfer: CreateTransferUseCase
) : ViewModel() {
    private val senderPhone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    private val _uiState = MutableStateFlow(
        TransferAmountUiState(
            target = savedStateHandle.get<String>(Routes.ARG_TARGET).orEmpty(),
            transferType = savedStateHandle.get<String>(Routes.ARG_TYPE)
                ?.let { name -> TransferType.entries.firstOrNull { it.name == name } }
                ?: TransferType.TO_CARD
        )
    )
    val uiState: StateFlow<TransferAmountUiState> = _uiState.asStateFlow()

    init {
        observeCards(senderPhone)
            .catch {  }
            .onEach { cards ->
                _uiState.update { state ->
                    val firstLoad = state.cards.isEmpty()
                    val cardCurrency = cards.firstOrNull()?.let { toCurrency(it.currency) }
                    if (firstLoad && cardCurrency != null) state.copy(cards = cards, currency = cardCurrency)
                    else state.copy(cards = cards)
                }
            }
            .launchIn(viewModelScope)
    }

    fun onAmountChange(raw: String) {
        _uiState.update { it.copy(amountText = sanitizeAmount(raw), error = null) }
    }

    fun onQuickAdd(value: Int) {
        _uiState.update {
            val newMinor = it.amountMinor + value * 100L
            it.copy(amountText = minorToPlain(newMinor), error = null)
        }
    }

    fun onCurrencySelected(currency: TransferCurrency) {
        _uiState.update { it.copy(currency = currency) }
    }

    fun onPurposeSelected(purpose: TransferPurpose) {
        _uiState.update { it.copy(purpose = purpose) }
    }

    fun onCardSelected(cardId: String) {
        _uiState.update { state ->
            val cardCurrency = state.cards.firstOrNull { it.id == cardId }?.let { toCurrency(it.currency) }
            state.copy(
                selectedCardId = cardId,
                currency = cardCurrency ?: state.currency,
                error = null
            )
        }
    }

    fun onContinueClick() {
        val state = _uiState.value
        val card = state.sourceCard ?: return
        if (!state.canContinue) return

        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val transfer = Transfer(
                senderPhone = senderPhone,
                recipient = state.target,
                recipientType = state.transferType,
                amountMinor = state.amountMinor,
                currency = state.currency,
                purpose = state.purpose,
                sourceCardId = card.id,
                sourceCardLast4 = card.maskedNumber.takeLast(4)
            )
            createTransfer(transfer).fold(
                onSuccess = { id -> _uiState.update { it.copy(isSaving = false, savedTransferId = id) } },
                onFailure = { e ->
                    val error = when (e) {
                        is InsufficientFundsException -> TransferError.INSUFFICIENT_FUNDS
                        is CardNotFoundException -> TransferError.CARD_NOT_FOUND
                        is CurrencyMismatchException -> TransferError.CURRENCY_MISMATCH
                        else -> TransferError.UNKNOWN
                    }
                    _uiState.update { it.copy(isSaving = false, error = error) }
                }
            )
        }
    }
    private fun toCurrency(code: String): TransferCurrency? =
        TransferCurrency.entries.firstOrNull { it.name.equals(code, ignoreCase = true) }
    private fun minorToPlain(minor: Long): String =
        BigDecimal.valueOf(minor, 2).stripTrailingZeros().toPlainString()
    private fun sanitizeAmount(raw: String): String {
        val normalized = raw.replace(',', '.')
        val dot = normalized.indexOf('.')
        val intRaw = (if (dot >= 0) normalized.substring(0, dot) else normalized)
            .filter(Char::isDigit).take(7)
        val intPart = if (intRaw.length > 1) intRaw.trimStart('0').ifEmpty { "0" } else intRaw
        if (dot < 0) return intPart
        val frac = normalized.substring(dot + 1).filter(Char::isDigit).take(2)
        return "${intPart.ifEmpty { "0" }}.$frac"
    }
}