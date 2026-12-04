package com.example.birbank_app.data.local

import android.content.Context
import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppTheme
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsLocalDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
    fun getLanguage(): AppLanguage = AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, null))
    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
    }
    fun getTheme(): AppTheme =
        prefs.getString(KEY_THEME, null)
            ?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() }
            ?: AppTheme.SYSTEM
    fun saveTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }
    fun getScreenshotsAllowed(): Boolean = prefs.getBoolean(KEY_SCREENSHOTS, true)
    fun saveScreenshotsAllowed(allowed: Boolean) {
        prefs.edit().putBoolean(KEY_SCREENSHOTS, allowed).apply()
    }
    private companion object {
        const val NAME = "app_settings"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_SCREENSHOTS = "screenshots_allowed"
    }
}