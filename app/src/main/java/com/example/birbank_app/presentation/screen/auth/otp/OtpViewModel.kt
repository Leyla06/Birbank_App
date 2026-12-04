package com.example.birbank_app.presentation.screen.auth.otp

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.usecase.SendOtpUseCase
import com.example.birbank_app.domain.usecase.SignInWithOtpUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import com.example.birbank_app.presentation.utils.Format
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

const val OTP_LENGTH = 6
const val OTP_VALIDITY_SECONDS = 180

data class OtpUiState(
    val maskedPhone: String = "",
    val otp: String = "",
    val timeLeft: Int = OTP_VALIDITY_SECONDS,
    val result: UiState<Unit> = UiState.Idle
) {
    val isLoading: Boolean get() = result.isLoading
}

@HiltViewModel
class OtpViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val signIn: SignInWithOtpUseCase,
    private val sendOtp: SendOtpUseCase
) : BaseViewModel<OtpUiState>(OtpUiState()) {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    private var timerJob: Job? = null
    init {
        updateState { it.copy(maskedPhone = Format.maskPhone(phoneNumber)) }
        startTimer()
    }
    fun onOtpChange(value: String) {
        if (currentState.isLoading) return
        val digits = value.filter(Char::isDigit).take(OTP_LENGTH)
        updateState { it.copy(otp = digits) }
        if (digits.length == OTP_LENGTH) verify(digits)
    }
    fun onResendClick() {
        if (currentState.isLoading) return
        updateState { it.copy(result = UiState.Loading, otp = "") }
        launchSafe(
            onError = { updateState { s -> s.copy(result = UiState.Error(R.string.generic_error)) } }
        ) {
            sendOtp(phoneNumber)
            updateState { it.copy(result = UiState.Idle) }
            startTimer()
        }
    }
    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }
    private fun verify(code: String) {
        updateState { it.copy(result = UiState.Loading) }
        launchSafe(
            onError = {
                updateState { s -> s.copy(otp = "", result = UiState.Error(R.string.generic_error)) }
            }
        ) {
            val isValid = signIn(phoneNumber, code)
            updateState {
                if (isValid) it.copy(result = UiState.Success(Unit))
                else it.copy(otp = "", result = UiState.Error(R.string.otp_wrong_code))
            }
        }
    }
    private fun startTimer() {
        timerJob?.cancel()
        updateState { it.copy(timeLeft = OTP_VALIDITY_SECONDS) }
        timerJob = viewModelScope.launch {
            while (currentState.timeLeft > 0) {
                delay(1000L)
                updateState { it.copy(timeLeft = it.timeLeft - 1) }
            }
        }
    }
}