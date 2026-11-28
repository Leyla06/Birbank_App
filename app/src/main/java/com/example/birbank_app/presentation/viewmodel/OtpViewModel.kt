package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.usecase.CreateUserIfNotExistsUseCase
import com.example.birbank_app.domain.usecase.GetFullNameUseCase
import com.example.birbank_app.domain.usecase.SaveFullNameUseCase
import com.example.birbank_app.domain.usecase.SaveSessionUseCase
import com.example.birbank_app.domain.usecase.SendOtpUseCase
import com.example.birbank_app.domain.usecase.VerifyOtpUseCase
import com.example.birbank_app.presentation.utils.Format
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val OTP_LENGTH = 6
const val OTP_VALIDITY_SECONDS = 180

data class OtpUiState(
    val maskedPhone: String = "",
    val otp: String = "",
    val timeLeft: Int = OTP_VALIDITY_SECONDS,
    val isLoading: Boolean = false
)

sealed interface OtpEvent {
    data object Success : OtpEvent
    data object WrongCode : OtpEvent
}

@HiltViewModel
class OtpViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyOtp: VerifyOtpUseCase,
    private val sendOtp: SendOtpUseCase,
    private val createUser: CreateUserIfNotExistsUseCase,
    private val saveSession: SaveSessionUseCase,
    private val getFullName: GetFullNameUseCase,
    private val saveFullName: SaveFullNameUseCase
) : ViewModel() {

    private val phoneNumber: String = savedStateHandle.get<String>("phone").orEmpty()

    private val _uiState = MutableStateFlow(OtpUiState(maskedPhone = Format.maskPhone(phoneNumber)))
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private val _events = Channel<OtpEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    fun onOtpChange(value: String) {
        if (_uiState.value.isLoading) return
        val digits = value.filter(Char::isDigit).take(OTP_LENGTH)
        _uiState.update { it.copy(otp = digits) }
        if (digits.length == OTP_LENGTH) verify(digits)
    }

    fun onResendClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, otp = "") }
            runCatching { sendOtp(phoneNumber) }
            _uiState.update { it.copy(isLoading = false) }
            startTimer()
        }
    }

    private fun verify(code: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val isValid = runCatching { verifyOtp(phoneNumber, code) }.getOrDefault(false)

            if (isValid) {
                runCatching { createUser(phoneNumber) }
                saveSession(phoneNumber)
                _uiState.update { it.copy(isLoading = false) }
                _events.send(OtpEvent.Success)
            }
            saveSession(phoneNumber)
            runCatching { getFullName(phoneNumber) }.getOrNull()
                ?.let { runCatching { saveFullName(it) } }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timeLeft = OTP_VALIDITY_SECONDS) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeLeft > 0) {
                delay(1000L)
                _uiState.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
        }
    }
}
