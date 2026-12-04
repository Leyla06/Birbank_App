package com.example.birbank_app.presentation.screen.settings

import com.example.birbank_app.domain.usecase.GetSessionUseCase
import com.example.birbank_app.domain.usecase.SetBiometricEnabledUseCase
import com.example.birbank_app.domain.usecase.SettingsUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

enum class SecurityAction {
    CHANGE_PASSCODE,
    ALLOWED_DEVICES,
    REMOTE_ACCOUNT_RESTRICTION,
    SECURE_TRANSFERS,
    RESTRICT_MONEY_REQUESTS,
    DELETE_PROFILE
}
data class SecurityUiState(
    val biometricEnabled: Boolean = false,
    val screenshotsAllowed: Boolean = true
)

@HiltViewModel
class SecurityViewModel @Inject constructor(
    getSession: GetSessionUseCase,
    private val settings: SettingsUseCase,
    private val setBiometricEnabled: SetBiometricEnabledUseCase
) : BaseViewModel<SecurityUiState>(
    SecurityUiState(screenshotsAllowed = settings.getSettings().screenshotsAllowed)
) {
    init {
        launchSafe(onError = {}) {
            val enabled = getSession()?.biometricEnabled ?: false
            updateState { it.copy(biometricEnabled = enabled) }
        }
    }
    fun onBiometricChange(enabled: Boolean) {
        val previous = currentState.biometricEnabled
        updateState { it.copy(biometricEnabled = enabled) }
        launchSafe(onError = { updateState { s -> s.copy(biometricEnabled = previous) } }) {
            setBiometricEnabled(enabled)
        }
    }
    fun onScreenshotsChange(allowed: Boolean) {
        settings.setScreenshotsAllowed(allowed)
        updateState { it.copy(screenshotsAllowed = allowed) }
    }
}