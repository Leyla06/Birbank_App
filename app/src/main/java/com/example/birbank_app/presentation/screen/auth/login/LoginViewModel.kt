package com.example.birbank_app.presentation.screen.auth.login

import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.usecase.SendOtpUseCase
import com.example.birbank_app.domain.usecase.ValidatePhoneUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class LoginUiState(
    val phoneNumber: String = "",
    val result: UiState<String> = UiState.Idle
) {
    val isLoading: Boolean get() = result.isLoading
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val sendOtp: SendOtpUseCase,
    private val validatePhone: ValidatePhoneUseCase
) : BaseViewModel<LoginUiState>(LoginUiState()) {
    fun onPhoneChange(value: String) {
        updateState { it.copy(phoneNumber = value.filter(Char::isDigit).take(PHONE_LENGTH)) }
    }
    fun onLoginClick() {
        val state = currentState
        if (state.isLoading || !validatePhone(state.phoneNumber)) return
        val fullPhone = "+994${state.phoneNumber}"
        execute(reduce = { copy(result = it) }) {
            sendOtp(fullPhone)
            fullPhone
        }
    }
    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }
    private companion object {
        const val PHONE_LENGTH = 9
    }
}