package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.model.PinVerifyResult
import com.example.birbank_app.domain.usecase.ClearSessionUseCase
import com.example.birbank_app.domain.usecase.GetFullNameUseCase
import com.example.birbank_app.domain.usecase.GetSessionUseCase
import com.example.birbank_app.domain.usecase.SaveFullNameUseCase
import com.example.birbank_app.domain.usecase.VerifyPinUseCase
import com.example.birbank_app.presentation.navigation.Routes
import com.example.birbank_app.presentation.utils.Format
import com.example.birbank_app.presentation.utils.Greeting
import com.example.birbank_app.presentation.utils.currentGreeting
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PinLoginUiState(
    val fullName: String = "",
    val greeting: Greeting = Greeting.MORNING,
    val enteredCount: Int = 0,
    val remainingAttempts: Int? = null,
    val biometricEnabled: Boolean = false
)

sealed interface PinLoginEvent {
    data class Success(val phone: String) : PinLoginEvent
    data object TooManyAttempts : PinLoginEvent
    data object LoggedOut : PinLoginEvent
}

@HiltViewModel
class PinLoginViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getSession: GetSessionUseCase,
    private val verifyPin: VerifyPinUseCase,
    private val clearSession: ClearSessionUseCase,
    private val getFullName: GetFullNameUseCase,
    private val saveFullName: SaveFullNameUseCase
) : ViewModel() {

    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()

    private var pin = ""
    private var isVerifying = false

    private val _uiState = MutableStateFlow(PinLoginUiState(greeting = currentGreeting()))
    val uiState: StateFlow<PinLoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<PinLoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val session = runCatching { getSession() }.getOrNull()
            _uiState.update {
                it.copy(
                    biometricEnabled = session?.biometricEnabled == true,
                    fullName = session?.fullName.orEmpty()
                )
            }
            if (session?.fullName.isNullOrBlank()) {
                val fetched = runCatching { getFullName(phoneNumber) }.getOrNull()
                if (!fetched.isNullOrBlank()) {
                    runCatching { saveFullName(fetched) }
                    _uiState.update { it.copy(fullName = fetched) }
                }
            }
        }
    }

    fun onNumberClick(number: String) {
        if (isVerifying || pin.length >= PIN_LENGTH) return
        pin += number
        _uiState.update { it.copy(enteredCount = pin.length) }
        if (pin.length == PIN_LENGTH) verify()
    }

    fun onBackspaceClick() {
        if (isVerifying || pin.isEmpty()) return
        pin = pin.dropLast(1)
        _uiState.update { it.copy(enteredCount = pin.length) }
    }
    fun onBiometricSuccess() {
        _events.trySend(PinLoginEvent.Success(phoneNumber))
    }
    fun onForgotPinClick() {
        viewModelScope.launch {
            clearSession()
            _events.send(PinLoginEvent.LoggedOut)
        }
    }
    private fun verify() {
        isVerifying = true
        viewModelScope.launch {
            when (val result = verifyPin(pin)) {
                PinVerifyResult.Success ->
                    _events.send(PinLoginEvent.Success(phoneNumber))

                is PinVerifyResult.Wrong -> {
                    pin = ""
                    _uiState.update {
                        it.copy(enteredCount = 0, remainingAttempts = result.remainingAttempts)
                    }
                }

                PinVerifyResult.Locked -> {
                    pin = ""
                    _uiState.update { it.copy(enteredCount = 0) }
                    _events.send(PinLoginEvent.TooManyAttempts)
                }
            }
            isVerifying = false
        }
    }
}