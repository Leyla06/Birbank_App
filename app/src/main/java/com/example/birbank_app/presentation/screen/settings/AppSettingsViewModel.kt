package com.example.birbank_app.presentation.screen.settings

import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppSettings
import com.example.birbank_app.domain.model.AppTheme
import com.example.birbank_app.domain.usecase.SettingsUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

enum class SettingsSheet { LANGUAGE, APPEARANCE }
data class AppSettingsUiState(
    val language: AppLanguage,
    val theme: AppTheme,
    val sheet: SettingsSheet? = null,
    val pendingLanguage: AppLanguage = language,
    val pendingTheme: AppTheme = theme
)

private fun AppSettings.toAppSettingsUiState() =
    AppSettingsUiState(language = language, theme = theme)

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    private val settings: SettingsUseCase
) : BaseViewModel<AppSettingsUiState>(settings.getSettings().toAppSettingsUiState()) {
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
}