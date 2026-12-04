package com.example.birbank_app.presentation.screen.settings

import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppSettings
import com.example.birbank_app.domain.model.AppTheme
import com.example.birbank_app.domain.usecase.GetSessionUseCase
import com.example.birbank_app.domain.usecase.SetBiometricEnabledUseCase
import com.example.birbank_app.domain.usecase.SettingsUseCase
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

private fun AppSettings.toMoreSettingsUiState() = MoreSettingsUiState(
    language = language,
    theme = theme,
    screenshotsAllowed = screenshotsAllowed
)

@HiltViewModel
class MoreSettingsViewModel @Inject constructor(
    getSession: GetSessionUseCase,
    private val settings: SettingsUseCase,
    private val setBiometricEnabled: SetBiometricEnabledUseCase
) : BaseViewModel<MoreSettingsUiState>(settings.getSettings().toMoreSettingsUiState()) {
    init {
        launchSafe(onError = {}) {
            val enabled = getSession()?.biometricEnabled ?: false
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
        settings.setLanguage(language)
    }
    fun onThemeConfirm() {
        val theme = currentState.pendingTheme
        updateState { it.copy(sheet = null, theme = theme) }
        settings.setTheme(theme)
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