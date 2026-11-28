package com.example.birbank_app.presentation.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

object BirTheme {
    val colors: BirColors
        @Composable @ReadOnlyComposable get() = LocalBirColors.current
}

private val LightScheme = lightColorScheme(
    primary = LightBirColors.brand,
    onPrimary = LightBirColors.onBrand,
    background = Color.White,
    onBackground = LightBirColors.textPrimary,
    surface = LightBirColors.surface,
    onSurface = LightBirColors.textPrimary,
    outline = LightBirColors.outline
)

private val DarkScheme = darkColorScheme(
    primary = DarkBirColors.brand,
    onPrimary = DarkBirColors.onBrand,
    background = DarkBirColors.screenBackground,
    onBackground = DarkBirColors.textPrimary,
    surface = DarkBirColors.surface,
    onSurface = DarkBirColors.textPrimary,
    outline = DarkBirColors.outline
)

@Composable
fun Birbank_AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val birColors = if (darkTheme) DarkBirColors else LightBirColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalBirColors provides birColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = Typography,
            content = content
        )
    }
}