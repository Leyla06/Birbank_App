package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.domain.usecase.ObserveRecipientsUseCase
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private const val CARD_LENGTH = 16
private const val PHONE_MIN = 9
private const val PHONE_MAX = 12

data class TransferRecipientUiState(
    val selectedType: TransferType = TransferType.TO_CARD,
    val input: String = "",
    val recipients: List<Recipient> = emptyList()
) {
    val isInputValid: Boolean
        get() = when (selectedType) {
            TransferType.TO_CARD -> input.length == CARD_LENGTH
            TransferType.BY_PHONE -> input.length in PHONE_MIN..PHONE_MAX
        }
}

@HiltViewModel
class TransferRecipientViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRecipients: ObserveRecipientsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferRecipientUiState())
    val uiState: StateFlow<TransferRecipientUiState> = _uiState.asStateFlow()

    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        observeRecipients(phone)
            .catch {  }
            .onEach { list -> _uiState.update { it.copy(recipients = list) } }
            .launchIn(viewModelScope)
    }

    fun onTypeSelected(type: TransferType) {
        _uiState.update { it.copy(selectedType = type, input = "") }
    }

    fun onInputChange(raw: String) {
        _uiState.update { state ->
            val max = if (state.selectedType == TransferType.TO_CARD) CARD_LENGTH else PHONE_MAX
            state.copy(input = raw.filter(Char::isDigit).take(max))
        }
    }
}