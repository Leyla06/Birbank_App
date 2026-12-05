package com.example.birbank_app.presentation.screen.cards

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.validation.CardValidator
import com.example.birbank_app.domain.model.DuplicateCardException
import com.example.birbank_app.domain.model.NewCard
import com.example.birbank_app.domain.repository.CardRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class LinkCardUiState(
    val mode: LinkCardMode,
    val number: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val result: UiState<Unit> = UiState.Idle
) {
    val isLoading: Boolean get() = result.isLoading
    val showNumberError: Boolean
        get() = number.length == CardValidator.NUMBER_LENGTH && !CardValidator.isValidNumber(number)
    val showExpiryError: Boolean
        get() = expiry.length == CardValidator.EXPIRY_LENGTH && !CardValidator.isValidExpiry(expiry)
    val canContinue: Boolean
        get() = CardValidator.isValidNumber(number) &&
                CardValidator.isValidExpiry(expiry) &&
                CardValidator.isValidCvv(cvv) &&
                !isLoading
}

@HiltViewModel
class LinkCardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository
) : BaseViewModel<LinkCardUiState>(savedStateHandle.toInitialState()) {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    fun onNumberChange(value: String) {
        updateState { it.copy(number = value.digitsOnly(CardValidator.NUMBER_LENGTH)) }
    }
    fun onExpiryChange(value: String) {
        updateState { it.copy(expiry = value.digitsOnly(CardValidator.EXPIRY_LENGTH)) }
    }
    fun onCvvChange(value: String) {
        updateState { it.copy(cvv = value.digitsOnly(CardValidator.CVV_LENGTH)) }
    }
    fun onContinueClick() {
        val state = currentState
        if (!state.canContinue) return
        val card = NewCard(name = state.mode.cardName, number = state.number, expiry = state.expiry)
        updateState { it.copy(result = UiState.Loading) }
        launchSafe(
            onError = { error ->
                updateState { s -> s.copy(result = UiState.Error(error.toMessageRes())) }
            }
        ) {
            cardRepository.addCard(phoneNumber, card)
            updateState { it.copy(result = UiState.Success(Unit)) }
        }
    }
    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }
    private fun String.digitsOnly(maxLength: Int): String = filter(Char::isDigit).take(maxLength)

    private fun Throwable.toMessageRes(): Int = when (this) {
        is DuplicateCardException -> R.string.link_card_duplicate
        else -> R.string.generic_error
    }
}

private fun SavedStateHandle.toInitialState() = LinkCardUiState(
    mode = get<String>(Routes.ARG_CARD_MODE)
        ?.let { name -> LinkCardMode.entries.firstOrNull { it.name == name } }
        ?: LinkCardMode.LINK_CARD
)