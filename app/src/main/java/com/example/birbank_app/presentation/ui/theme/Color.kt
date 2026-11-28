package com.example.birbank_app.presentation.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class BirColors(
    val isDark: Boolean,
    val screenBackground: Color,
    val surface: Color,
    val chip: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val brand: Color,
    val onBrand: Color,
    val link: Color,
    val navBar: Color,
    val purple: Color,
    val income: Color
)

val LightBirColors = BirColors(
    isDark = false,
    screenBackground = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF),
    chip = Color(0xFFEFEFEF),
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF8E8E93),
    outline = Color(0xFFCCCCCC),
    brand = Color(0xFFFF003A),
    onBrand = Color(0xFFFFFFFF),
    link = Color(0xFF0052FF),
    navBar = Color(0xFFFFFFFF),
    purple = Color(0xFF7B3FE4),
    income = Color(0xFF1FA45B),
    )

val DarkBirColors = BirColors(
    isDark = true,
    screenBackground = Color(0xFF0E0E10),
    surface = Color(0xFF1C1C1F),
    chip = Color(0xFF2A2A2D),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF9A9AA0),
    outline = Color(0xFF3A3A3E),
    brand = Color(0xFFFF2D55),
    onBrand = Color(0xFFFFFFFF),
    link = Color(0xFF2AA8FF),
    navBar = Color(0xFF141416),
    purple = Color(0xFF9B5DE5),
    income = Color(0xFF3DDC84)
)

val LocalBirColors = staticCompositionLocalOf { LightBirColors }