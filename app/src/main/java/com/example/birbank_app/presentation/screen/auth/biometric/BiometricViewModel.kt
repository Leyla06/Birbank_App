package com.example.birbank_app.presentation.screen.auth.biometric

import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.usecase.SetBiometricEnabledUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class BiometricUiState(
    val result: UiState<Unit> = UiState.Idle
)

@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val setBiometricEnabled: SetBiometricEnabledUseCase
) : BaseViewModel<BiometricUiState>(BiometricUiState()) {
    fun onActivated() {
        execute(reduce = { copy(result = it) }) { setBiometricEnabled(true) }
    }
    fun onSkip() {
        updateState { it.copy(result = UiState.Success(Unit)) }
    }
    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }
}