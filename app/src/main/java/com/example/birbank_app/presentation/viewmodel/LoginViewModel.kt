package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.usecase.SendOtpUseCase
import com.example.birbank_app.domain.usecase.ValidatePhoneUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val phoneNumber: String = "",
    val isLoading: Boolean = false
)

sealed interface LoginEvent {
    data class NavigateToOtp(val fullPhoneNumber: String) : LoginEvent
    data class ShowError(val message: String) : LoginEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val sendOtp: SendOtpUseCase,
    private val validatePhone: ValidatePhoneUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phoneNumber = value.filter(Char::isDigit).take(9)) }
    }

    fun onLoginClick() {
        val state = _uiState.value
        if (state.isLoading || !validatePhone(state.phoneNumber)) return

        val fullPhone = "+994${state.phoneNumber}"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { sendOtp(fullPhone) }
                .onSuccess { _events.send(LoginEvent.NavigateToOtp(fullPhone)) }
                .onFailure { _events.send(LoginEvent.ShowError(it.message ?: "Xəta baş verdi")) }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}