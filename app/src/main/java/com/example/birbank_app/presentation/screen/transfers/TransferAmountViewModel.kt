package com.example.birbank_app.presentation.screen.transfers

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.model.BankCard
import com.example.birbank_app.domain.model.CardNotFoundException
import com.example.birbank_app.domain.model.CurrencyMismatchException
import com.example.birbank_app.domain.model.InsufficientFundsException
import com.example.birbank_app.domain.model.Transfer
import com.example.birbank_app.domain.model.TransferCurrency
import com.example.birbank_app.domain.model.TransferPurpose
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.domain.model.TransferValidation
import com.example.birbank_app.domain.repository.CardRepository
import com.example.birbank_app.domain.usecase.CreateTransferUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject

data class TransferAmountUiState(
    val target: String,
    val transferType: TransferType,
    val cardsResult: UiState<List<BankCard>> = UiState.Loading,
    val selectedCardId: String? = null,
    val amountText: String = "",
    val currency: TransferCurrency = TransferCurrency.AZN,
    val purpose: TransferPurpose = TransferPurpose.DEBT_PAYMENT,
    val validation: TransferValidation = TransferValidation(),
    val transfer: UiState<String> = UiState.Idle
) {
    val cards: List<BankCard> get() = cardsResult.dataOrNull.orEmpty()
    val sourceCard: BankCard?
        get() = cards.firstOrNull { it.id == selectedCardId } ?: cards.firstOrNull()
    val amountMinor: Long
        get() = amountText.toBigDecimalOrNull()?.movePointRight(2)?.toLong() ?: 0L
    val currencyMismatch: Boolean get() = validation.currencyMismatch
    val insufficientFunds: Boolean get() = validation.insufficientFunds
    val isSaving: Boolean get() = transfer.isLoading
    val canContinue: Boolean get() = validation.canTransfer && !isSaving
}

@HiltViewModel
class TransferAmountViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    cardRepository: CardRepository,
    private val createTransfer: CreateTransferUseCase
) : BaseViewModel<TransferAmountUiState>(savedStateHandle.toInitialState()) {
    private val senderPhone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    init {
        cardRepository.observeCards(senderPhone).collectSafely(
            onError = { updateState { s -> s.copy(cardsResult = UiState.Error(R.string.home_load_error)) } }
        ) { cards ->
            updateState { state ->
                val firstLoad = state.cards.isEmpty()
                val cardCurrency = cards.firstOrNull()?.let { toCurrency(it.currency) }
                state.copy(
                    cardsResult = UiState.Success(cards),
                    currency = if (firstLoad && cardCurrency != null) cardCurrency else state.currency
                ).validated()
            }
        }
    }
    fun onAmountChange(raw: String) {
        updateState {
            it.copy(amountText = sanitizeAmount(raw), transfer = UiState.Idle).validated()
        }
    }
    fun onQuickAdd(value: Int) {
        updateState {
            val newMinor = it.amountMinor + value * 100L
            it.copy(amountText = minorToPlain(newMinor), transfer = UiState.Idle).validated()
        }
    }
    fun onCurrencySelected(currency: TransferCurrency) {
        updateState { it.copy(currency = currency).validated() }
    }
    fun onPurposeSelected(purpose: TransferPurpose) {
        updateState { it.copy(purpose = purpose) }
    }
    fun onCardSelected(cardId: String) {
        updateState { state ->
            val cardCurrency = state.cards.firstOrNull { it.id == cardId }?.let { toCurrency(it.currency) }
            state.copy(
                selectedCardId = cardId,
                currency = cardCurrency ?: state.currency,
                transfer = UiState.Idle
            ).validated()
        }
    }
    fun onContinueClick() {
        val state = currentState
        val card = state.sourceCard ?: return
        if (!state.canContinue) return
        updateState { it.copy(transfer = UiState.Loading) }
        launchSafe(
            onError = { updateState { s -> s.copy(transfer = UiState.Error(R.string.transfer_save_error)) } }
        ) {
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
                onSuccess = { id -> updateState { it.copy(transfer = UiState.Success(id)) } },
                onFailure = { e -> updateState { it.copy(transfer = UiState.Error(e.toMessageRes())) } }
            )
        }
    }
    fun onTransferConsumed() {
        updateState { it.copy(transfer = UiState.Idle) }
    }
    private fun TransferAmountUiState.validated(): TransferAmountUiState =
        copy(validation = TransferValidation.of(sourceCard, amountMinor, currency))
    private fun Throwable.toMessageRes(): Int = when (this) {
        is InsufficientFundsException -> R.string.transfer_insufficient_funds
        is CardNotFoundException -> R.string.transfer_card_not_found
        is CurrencyMismatchException -> R.string.transfer_currency_mismatch
        else -> R.string.transfer_save_error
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
private fun SavedStateHandle.toInitialState() = TransferAmountUiState(
    target = get<String>(Routes.ARG_TARGET).orEmpty(),
    transferType = get<String>(Routes.ARG_TYPE)
        ?.let { name -> TransferType.entries.firstOrNull { it.name == name } }
        ?: TransferType.TO_CARD
)