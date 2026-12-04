package com.example.birbank_app.presentation.screen.mobile

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.domain.usecase.ObserveMobilePaymentCatalogUseCase
import com.example.birbank_app.domain.usecase.RecordMobilePaymentUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MobilePaymentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCatalog: ObserveMobilePaymentCatalogUseCase,
    private val recordMobilePayment: RecordMobilePaymentUseCase
) : BaseViewModel<MobilePaymentUiState>(MobilePaymentUiState()) {
    private val userPhone: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    init {
        observeCatalog(userPhone).collectUiState(
            errorMessage = R.string.generic_error,
            reduce = { copy(catalogState = it) }
        )
    }
    fun onSearchQueryChange(query: String) {
        updateState { it.copy(searchQuery = query) }
    }
    fun onOpenManualInput() {
        updateState { it.copy(step = MobileStep.MANUAL_INPUT, manualDigits = "") }
    }
    fun onBackToSelection() {
        updateState { it.copy(step = MobileStep.SELECTION, manualDigits = "") }
    }
    fun onManualDigitsChange(raw: String) {
        val cleaned = raw.filter(Char::isDigit).take(MobilePaymentUiState.REQUIRED_DIGITS)
        updateState { it.copy(manualDigits = cleaned) }
    }
    fun onPhoneChosenForPayment(targetPhone: String, title: String = "") {
        launchSafe(onError = { }) {
            recordMobilePayment(
                userPhone = userPhone,
                targetPhone = targetPhone,
                title = title
            )
        }
    }
}