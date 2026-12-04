package com.example.birbank_app.presentation.screen.transfers

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.base.BaseViewModel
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
) : BaseViewModel<TransferSuccessUiState>(savedStateHandle.toUiState())

private fun SavedStateHandle.toUiState() = TransferSuccessUiState(
    target = get<String>(Routes.ARG_TARGET).orEmpty(),
    transferType = get<String>(Routes.ARG_TYPE)
        ?.let { name -> TransferType.entries.firstOrNull { it.name == name } }
        ?: TransferType.TO_CARD,
    amountMinor = get<String>(Routes.ARG_AMOUNT)?.toLongOrNull() ?: 0L,
    currency = get<String>(Routes.ARG_CURRENCY).orEmpty()
)