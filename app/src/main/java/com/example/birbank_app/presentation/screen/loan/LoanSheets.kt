package com.example.birbank_app.presentation.screen.loan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birbank_app.R
import com.example.birbank_app.presentation.theme.BirTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanSheet(onDismiss: () -> Unit, onGetClick: () -> Unit) {
    val colors = BirTheme.colors
    var showDetails by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.screenBackground) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(if (showDetails) R.string.loan_cash else R.string.loan_get_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            if (!showDetails) {
                LoanOption(
                    title = stringResource(R.string.loan_cash),
                    subtitle = stringResource(R.string.loan_cash_sub),
                    onClick = { showDetails = true }
                )
                LoanOption(
                    title = stringResource(R.string.loan_bol_ode),
                    subtitle = stringResource(R.string.loan_bol_ode_sub),
                    onClick = { }
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.get_money),
                    contentDescription = null,
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.CenterHorizontally)
                )
                Text(
                    text = stringResource(R.string.loan_description),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                LoanInfo("From 10,9 %", stringResource(R.string.loan_rate))
                LoanInfo("80 000 ₼", stringResource(R.string.loan_limit))
                LoanInfo("59", stringResource(R.string.loan_period_months))
                Button(
                    onClick = onGetClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(stringResource(R.string.loan_get)) }
            }
        }
    }
}
@Composable
private fun LoanOption(title: String, subtitle: String, onClick: () -> Unit) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 16.sp, color = colors.textPrimary)
            Text(text = subtitle, fontSize = 13.sp, color = colors.textSecondary)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
}

@Composable
private fun LoanInfo(value: String, label: String) {
    val colors = BirTheme.colors
    Column {
        Text(text = value, fontSize = 17.sp, color = colors.textPrimary)
        Text(text = label, fontSize = 12.sp, color = colors.textSecondary)
    }
}