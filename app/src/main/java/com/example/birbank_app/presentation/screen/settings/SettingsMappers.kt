package com.example.birbank_app.presentation.screen.settings

import androidx.annotation.StringRes
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppTheme

enum class AppSettingsAction { GOOGLE_PAY, TERMS }

fun AppLanguage.nativeName(): String = when (this) {
    AppLanguage.AZ -> "Azərbaycan"
    AppLanguage.EN -> "English"
    AppLanguage.RU -> "Русский"
}

@StringRes
fun AppTheme.labelRes(): Int = when (this) {
    AppTheme.LIGHT -> R.string.theme_light
    AppTheme.DARK -> R.string.theme_dark
    AppTheme.SYSTEM -> R.string.theme_system
}