package com.example.birbank_app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BankCardThumb(last4: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 64.dp, height = 44.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF2B2B2E)),
        contentAlignment = Alignment.BottomEnd
    ) {
        Text(
            text = "•$last4",
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            modifier = Modifier.padding(bottom = 2.dp, end = 4.dp),
        )
    }
}