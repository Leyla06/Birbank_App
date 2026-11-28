package com.example.birbank_app.presentation.utils

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import com.example.birbank_app.presentation.ui.theme.BirTheme

private val ShimmerBaseLight = Color(0xFFE6E6E8)
private val ShimmerHighlightLight = Color(0xFFF6F6F7)
private val ShimmerBaseDark = Color(0xFF2A2A2D)
private val ShimmerHighlightDark = Color(0xFF3C3C40)

@Composable
fun Modifier.shimmer(): Modifier {
    val isDark = BirTheme.colors.isDark
    val base = if (isDark) ShimmerBaseDark else ShimmerBaseLight
    val highlight = if (isDark) ShimmerHighlightDark else ShimmerHighlightLight

    val transition = rememberInfiniteTransition(label = "shimmer")
    val offsetX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1500f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing)),
        label = "shimmerOffset"
    )

    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(offsetX - 400f, 0f),
        end = Offset(offsetX, 0f)
    )
    return this.background(brush)
}
