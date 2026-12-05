package com.example.birbank_app.presentation.screen.loan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.CashLoanTerms
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.formatMoney
import kotlin.math.roundToInt

@Composable
fun CashLoanRoute(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: CashLoanViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = BirTheme.colors
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSuccess()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = colors.textPrimary
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.loan_cash),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(stringResource(R.string.loan_confirmed_limit), color = colors.textSecondary)
            Text(stringResource(R.string.loan_amount), color = colors.textPrimary)
            Text(
                text = "${state.amount} ₼",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Slider(
                value = state.amount.toFloat(),
                onValueChange = { viewModel.onAmountChanged(it.roundToInt()) },
                valueRange = CashLoanTerms.MIN_AMOUNT.toFloat()..CashLoanTerms.MAX_AMOUNT.toFloat()
            )
            Text(stringResource(R.string.loan_period), color = colors.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CashLoanTerms.PERIODS.forEach { months ->
                    FilterChip(
                        selected = state.months == months,
                        onClick = { viewModel.onPeriodSelected(months) },
                        label = { Text(stringResource(R.string.loan_months_short, months)) }
                    )
                }
            }
            LoanLine(stringResource(R.string.loan_annual_rate), "${CashLoanTerms.ANNUAL_RATE}%")
            LoanLine(stringResource(R.string.loan_monthly), state.monthlyPayment.formatMoney())
            LoanLine(stringResource(R.string.loan_fee), "${CashLoanTerms.FEE_PERCENT}%")
            LoanLine(stringResource(R.string.loan_cashout_fee), "0%")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.loan_insurance), color = colors.textPrimary)
                    Text(
                        text = CashLoanTerms.INSURANCE_PRICE.formatMoney(),
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
                Checkbox(checked = state.insured, onCheckedChange = viewModel::onInsuranceChanged)
            }
        }
        HorizontalDivider(color = colors.chip)
        state.error?.let {
            Text(stringResource(it), color = colors.brand, modifier = Modifier.padding(horizontal = 16.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.loan_you_get), color = colors.textSecondary)
                Text(
                    text = state.receivedAmount.formatMoney(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            Button(onClick = viewModel::onContinue, enabled = !state.isSaving) {
                Text(stringResource(R.string.loan_continue))
            }
        }
    }
}

@Composable
private fun LoanLine(label: String, value: String) {
    val colors = BirTheme.colors
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, color = colors.textSecondary, modifier = Modifier.weight(1f))
        Text(text = value, fontWeight = FontWeight.Bold, color = colors.textPrimary)
    }
}