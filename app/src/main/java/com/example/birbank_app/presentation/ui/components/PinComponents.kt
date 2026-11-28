package com.example.birbank_app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.ui.theme.BirTheme

@Composable
fun PinDots(length: Int, filledCount: Int, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until length) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (i < filledCount) colors.textPrimary else Color.Transparent)
                    .border(2.dp, colors.textSecondary, CircleShape)
            )
        }
    }
}


@Composable
fun PinKeypad(
    onNumberClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    bottomLeft: @Composable () -> Unit = {},
    bottomRight: @Composable () -> Unit = {}
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { digit ->
                    KeyCell { DigitKey(digit = digit, onClick = { onNumberClick(digit) }) }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            KeyCell { bottomLeft() }
            KeyCell { DigitKey(digit = "0", onClick = { onNumberClick("0") }) }
            KeyCell { bottomRight() }
        }
    }
}

@Composable
fun PinBackspaceKey(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.delete),
            contentDescription = "Sil",
            tint = BirTheme.colors.textPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun RowScope.KeyCell(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(56.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun DigitKey(digit: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 20.sp,
            fontWeight = FontWeight.Normal,
            color = BirTheme.colors.textPrimary
        )
    }
}