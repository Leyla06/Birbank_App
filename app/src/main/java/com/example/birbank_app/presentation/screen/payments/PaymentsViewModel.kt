package com.example.birbank_app.presentation.screen.payments

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.domain.repository.RecipientRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class PaymentsUiState(
    val selectedTransferType: TransferType = TransferType.TO_CARD,
    val recipients: UiState<List<Recipient>> = UiState.Loading
)

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    recipientRepository: RecipientRepository
) : BaseViewModel<PaymentsUiState>(PaymentsUiState()) {
    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        recipientRepository.observeFrequentRecipients(phone)
            .collectUiState(R.string.payments_load_error) { copy(recipients = it) }
    }
    fun onTransferTypeSelected(type: TransferType) {
        updateState { it.copy(selectedTransferType = type) }
    }
}