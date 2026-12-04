package com.example.birbank_app.data.repository

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.birbank_app.data.local.SettingsLocalDataSource
import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppTheme
import com.example.birbank_app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val local: SettingsLocalDataSource
) : SettingsRepository {
    private val _language = MutableStateFlow(local.getLanguage())
    private val _theme = MutableStateFlow(local.getTheme())
    private val _screenshotsAllowed = MutableStateFlow(local.getScreenshotsAllowed())
    override val language: StateFlow<AppLanguage> = _language.asStateFlow()
    override val theme: StateFlow<AppTheme> = _theme.asStateFlow()
    override val screenshotsAllowed: StateFlow<Boolean> = _screenshotsAllowed.asStateFlow()
    override fun applyStoredLanguage() = applyLocale(_language.value)
    override fun setLanguage(language: AppLanguage) {
        if (language == _language.value) return
        local.saveLanguage(language)
        _language.value = language
        applyLocale(language)
    }
    override fun setTheme(theme: AppTheme) {
        if (theme == _theme.value) return
        local.saveTheme(theme)
        _theme.value = theme
    }
    override fun setScreenshotsAllowed(allowed: Boolean) {
        local.saveScreenshotsAllowed(allowed)
        _screenshotsAllowed.value = allowed
    }
    private fun applyLocale(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }
}