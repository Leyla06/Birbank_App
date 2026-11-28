package com.example.birbank_app.presentation.utils

import androidx.compose.ui.graphics.Color

fun parseHexColor(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return runCatching { Color(android.graphics.Color.parseColor(hex.trim())) }.getOrNull()
}