package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class TransferSuccessUiState(
    val target: String,
    val transferType: TransferType,
    val amountMinor: Long,
    val currency: String
)

@HiltViewModel
class TransferSuccessViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val uiState = TransferSuccessUiState(
        target = savedStateHandle.get<String>(Routes.ARG_TARGET).orEmpty(),
        transferType = savedStateHandle.get<String>(Routes.ARG_TYPE)
            ?.let { name -> TransferType.entries.firstOrNull { it.name == name } }
            ?: TransferType.TO_CARD,
        amountMinor = savedStateHandle.get<String>(Routes.ARG_AMOUNT)?.toLongOrNull() ?: 0L,
        currency = savedStateHandle.get<String>(Routes.ARG_CURRENCY).orEmpty()
    )
}
