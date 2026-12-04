package com.example.birbank_app.presentation.screen.auth.pin

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.PinVerifyResult
import com.example.birbank_app.domain.usecase.ClearSessionUseCase
import com.example.birbank_app.domain.usecase.GetFullNameUseCase
import com.example.birbank_app.domain.usecase.GetSessionUseCase
import com.example.birbank_app.domain.usecase.SaveFullNameUseCase
import com.example.birbank_app.domain.usecase.VerifyPinUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import com.example.birbank_app.presentation.utils.Greeting
import com.example.birbank_app.presentation.utils.currentGreeting
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface PinLoginOutcome {
    data class LoggedIn(val phone: String) : PinLoginOutcome
    data object Locked : PinLoginOutcome
    data object LoggedOut : PinLoginOutcome
}

data class PinLoginUiState(
    val fullName: String = "",
    val greeting: Greeting = Greeting.MORNING,
    val enteredCount: Int = 0,
    val remainingAttempts: Int? = null,
    val biometricEnabled: Boolean = false,
    val result: UiState<PinLoginOutcome> = UiState.Idle
)

@HiltViewModel
class PinLoginViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getSession: GetSessionUseCase,
    private val verifyPin: VerifyPinUseCase,
    private val clearSession: ClearSessionUseCase,
    private val getFullName: GetFullNameUseCase,
    private val saveFullName: SaveFullNameUseCase
) : BaseViewModel<PinLoginUiState>(PinLoginUiState(greeting = currentGreeting())) {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    private var pin = ""
    private var isVerifying = false
    init {
        loadSession()
    }
    fun onNumberClick(number: String) {
        if (isVerifying || pin.length >= PIN_LENGTH) return
        pin += number
        updateState { it.copy(enteredCount = pin.length) }
        if (pin.length == PIN_LENGTH) verify()
    }
    fun onBackspaceClick() {
        if (isVerifying || pin.isEmpty()) return
        pin = pin.dropLast(1)
        updateState { it.copy(enteredCount = pin.length) }
    }
    fun onBiometricSuccess() {
        updateState { it.copy(result = UiState.Success(PinLoginOutcome.LoggedIn(phoneNumber))) }
    }
    fun onForgotPinClick() {
        launchSafe(
            onError = { updateState { s -> s.copy(result = UiState.Error(R.string.generic_error)) } }
        ) {
            clearSession()
            updateState { it.copy(result = UiState.Success(PinLoginOutcome.LoggedOut)) }
        }
    }
    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }
    private fun loadSession() {
        launchSafe(onError = { }) {
            val session = getSession()
            updateState {
                it.copy(
                    biometricEnabled = session?.biometricEnabled == true,
                    fullName = session?.fullName.orEmpty()
                )
            }
            if (session?.fullName.isNullOrBlank()) {
                val fetched = getFullName(phoneNumber)
                if (!fetched.isNullOrBlank()) {
                    saveFullName(fetched)
                    updateState { it.copy(fullName = fetched) }
                }
            }
        }
    }
    private fun verify() {
        isVerifying = true
        launchSafe(
            onError = {
                pin = ""
                updateState { s -> s.copy(enteredCount = 0, result = UiState.Error(R.string.generic_error)) }
            }
        ) {
            try {
                handleVerifyResult(verifyPin(pin))
            } finally {
                isVerifying = false
            }
        }
    }

    private fun handleVerifyResult(result: PinVerifyResult) {
        when (result) {
            PinVerifyResult.Success ->
                updateState { it.copy(result = UiState.Success(PinLoginOutcome.LoggedIn(phoneNumber))) }
            is PinVerifyResult.Wrong -> {
                pin = ""
                updateState { it.copy(enteredCount = 0, remainingAttempts = result.remainingAttempts) }
            }
            PinVerifyResult.Locked -> {
                pin = ""
                updateState { it.copy(enteredCount = 0, result = UiState.Success(PinLoginOutcome.Locked)) }
            }
        }
    }
}