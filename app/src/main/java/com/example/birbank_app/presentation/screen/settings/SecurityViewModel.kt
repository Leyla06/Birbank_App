package com.example.birbank_app.presentation.screen.settings

import com.example.birbank_app.domain.repository.SessionRepository
import com.example.birbank_app.domain.repository.SettingsRepository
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
    private val sessionRepository: SessionRepository,
    private val settingsRepository: SettingsRepository
) : BaseViewModel<SecurityUiState>(
    SecurityUiState(screenshotsAllowed = settingsRepository.screenshotsAllowed.value)
) {
    init {
        launchSafe(onError = {}) {
            val enabled = sessionRepository.getSession()?.biometricEnabled ?: false
            updateState { it.copy(biometricEnabled = enabled) }
        }
    }
    fun onBiometricChange(enabled: Boolean) {
        val previous = currentState.biometricEnabled
        updateState { it.copy(biometricEnabled = enabled) }
        launchSafe(onError = { updateState { s -> s.copy(biometricEnabled = previous) } }) {
            sessionRepository.setBiometricEnabled(enabled)
        }
    }
    fun onScreenshotsChange(allowed: Boolean) {
        settingsRepository.setScreenshotsAllowed(allowed)
        updateState { it.copy(screenshotsAllowed = allowed) }
    }
}