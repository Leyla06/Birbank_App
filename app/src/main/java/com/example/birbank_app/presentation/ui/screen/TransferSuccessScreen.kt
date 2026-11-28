package com.example.birbank_app.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.ui.components.SuccessBadge
import com.example.birbank_app.presentation.ui.components.TransferSummaryCard
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.utils.formatMoney
import com.example.birbank_app.presentation.viewmodel.TransferSuccessUiState
import com.example.birbank_app.presentation.viewmodel.TransferSuccessViewModel

@Composable
fun TransferSuccessRoute(
    onDoneClick: () -> Unit,
    viewModel: TransferSuccessViewModel = hiltViewModel()
) {
    TransferSuccessScreen(state = viewModel.uiState, onDoneClick = onDoneClick)
}

@Composable
fun TransferSuccessScreen(
    state: TransferSuccessUiState,
    onDoneClick: () -> Unit
) {
    val colors = BirTheme.colors
    val amount = (state.amountMinor / 100.0).formatMoney(state.currency.ifEmpty { "AZN" })
    val recipient =
        if (state.transferType == TransferType.TO_CARD) "•${state.target.takeLast(4)}" else state.target
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SuccessBadge()
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.transfer_success_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = amount,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(24.dp))
            TransferSummaryCard(
                recipient = recipient,
                amount = amount,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Button(
            onClick = onDoneClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(48.dp)
        ) {
            Text(
                text = stringResource(R.string.transfer_success_done),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}