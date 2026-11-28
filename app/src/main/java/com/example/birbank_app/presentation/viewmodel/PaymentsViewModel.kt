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

data class PaymentsUiState(
    val selectedTransferType: TransferType = TransferType.TO_CARD,
    val recipients: List<Recipient> = emptyList()
)

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRecipients: ObserveRecipientsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentsUiState())
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        observeRecipients(phone)
            .catch {  }
            .onEach { list -> _uiState.update { it.copy(recipients = list) } }
            .launchIn(viewModelScope)
    }

    fun onTransferTypeSelected(type: TransferType) {
        _uiState.update { it.copy(selectedTransferType = type) }
    }
}