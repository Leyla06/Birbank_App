package com.example.birbank_app.presentation.screen.settings

import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppTheme
import com.example.birbank_app.domain.repository.SessionRepository
import com.example.birbank_app.domain.repository.SettingsRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

enum class MoreSettingsAction {
    SECURE_TRANSFERS,
    RESTRICT_MONEY_REQUESTS,
    CHANGE_PASSCODE,
    ALLOWED_DEVICES,
    TERMS
}

data class MoreSettingsUiState(
    val language: AppLanguage,
    val theme: AppTheme,
    val biometricEnabled: Boolean = false,
    val screenshotsAllowed: Boolean = true,
    val sheet: SettingsSheet? = null,
    val pendingLanguage: AppLanguage = language,
    val pendingTheme: AppTheme = theme
)

@HiltViewModel
class MoreSettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val sessionRepository: SessionRepository
) : BaseViewModel<MoreSettingsUiState>(
    MoreSettingsUiState(
        language = settingsRepository.language.value,
        theme = settingsRepository.theme.value,
        screenshotsAllowed = settingsRepository.screenshotsAllowed.value
    )
) {
    init {
        launchSafe(onError = {}) {
            val enabled = sessionRepository.getSession()?.biometricEnabled ?: false
            updateState { it.copy(biometricEnabled = enabled) }
        }
    }
    fun onLanguageClick() {
        updateState { it.copy(sheet = SettingsSheet.LANGUAGE, pendingLanguage = it.language) }
    }
    fun onAppearanceClick() {
        updateState { it.copy(sheet = SettingsSheet.APPEARANCE, pendingTheme = it.theme) }
    }
    fun onLanguagePicked(language: AppLanguage) {
        updateState { it.copy(pendingLanguage = language) }
    }
    fun onThemePicked(theme: AppTheme) {
        updateState { it.copy(pendingTheme = theme) }
    }
    fun onSheetDismiss() {
        updateState { it.copy(sheet = null) }
    }
    fun onLanguageConfirm() {
        val language = currentState.pendingLanguage
        updateState { it.copy(sheet = null, language = language) }
        settingsRepository.setLanguage(language)
    }
    fun onThemeConfirm() {
        val theme = currentState.pendingTheme
        updateState { it.copy(sheet = null, theme = theme) }
        settingsRepository.setTheme(theme)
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