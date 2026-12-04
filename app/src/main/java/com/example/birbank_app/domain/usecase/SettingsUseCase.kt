package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppSettings
import com.example.birbank_app.domain.model.AppTheme
import com.example.birbank_app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class SettingsUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    val theme: StateFlow<AppTheme> get() = repository.theme
    val screenshotsAllowed: StateFlow<Boolean> get() = repository.screenshotsAllowed
    fun getSettings(): AppSettings = AppSettings(
        language = repository.language.value,
        theme = repository.theme.value,
        screenshotsAllowed = repository.screenshotsAllowed.value
    )
    fun setLanguage(language: AppLanguage) = repository.setLanguage(language)
    fun setTheme(theme: AppTheme) = repository.setTheme(theme)
    fun setScreenshotsAllowed(allowed: Boolean) = repository.setScreenshotsAllowed(allowed)
    fun applyStoredLanguage() = repository.applyStoredLanguage()
}