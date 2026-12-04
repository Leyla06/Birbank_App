package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppTheme
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val language: StateFlow<AppLanguage>
    val theme: StateFlow<AppTheme>
    val screenshotsAllowed: StateFlow<Boolean>
    fun applyStoredLanguage()
    fun setLanguage(language: AppLanguage)
    fun setTheme(theme: AppTheme)
    fun setScreenshotsAllowed(allowed: Boolean)
}