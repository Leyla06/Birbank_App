package com.example.birbank_app.domain.model

enum class AppLanguage(val tag: String) {
    AZ("az"), EN("en"), RU("ru");

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: AZ
    }
}

enum class AppTheme { LIGHT, DARK, SYSTEM }
data class AppSettings(
    val language: AppLanguage,
    val theme: AppTheme,
    val screenshotsAllowed: Boolean
)