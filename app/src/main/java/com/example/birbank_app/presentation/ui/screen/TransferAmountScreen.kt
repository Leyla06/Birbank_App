package com.example.birbank_app.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.TransferCurrency
import com.example.birbank_app.domain.model.TransferPurpose
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.ui.components.AmountInput
import com.example.birbank_app.presentation.ui.components.PurposeChip
import com.example.birbank_app.presentation.ui.components.QuickAmountChips
import com.example.birbank_app.presentation.ui.components.TransferBottomBar
import com.example.birbank_app.presentation.ui.components.TransferTargetRow
import com.example.birbank_app.presentation.ui.components.TransferTopBar
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.TransferAmountUiState
import com.example.birbank_app.presentation.viewmodel.TransferAmountViewModel
import com.example.birbank_app.presentation.viewmodel.TransferError

@Composable
fun TransferAmountRoute(
    onBackClick: () -> Unit,
    onTransferSaved: (
        target: String,
        type: TransferType,
        amountMinor: Long,
        currency: TransferCurrency
    ) -> Unit,
    viewModel: TransferAmountViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.savedTransferId) {
        if (state.savedTransferId != null) {
            onTransferSaved(state.target, state.transferType, state.amountMinor, state.currency)
        }
    }
    TransferAmountScreen(
        state = state,
        onBackClick = onBackClick,
        onAmountChange = viewModel::onAmountChange,
        onQuickAdd = viewModel::onQuickAdd,
        onCurrencySelected = viewModel::onCurrencySelected,
        onPurposeSelected = viewModel::onPurposeSelected,
        onCardSelected = viewModel::onCardSelected,
        onContinueClick = viewModel::onContinueClick
    )
}

@Composable
fun TransferAmountScreen(
    state: TransferAmountUiState,
    onBackClick: () -> Unit,
    onAmountChange: (String) -> Unit,
    onQuickAdd: (Int) -> Unit,
    onCurrencySelected: (TransferCurrency) -> Unit,
    onPurposeSelected: (TransferPurpose) -> Unit,
    onCardSelected: (String) -> Unit,
    onContinueClick: () -> Unit
) {
    val colors = BirTheme.colors
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        TransferTopBar(
            title = R.string.transfer_title,
            onBackClick = onBackClick,
            backInCircle = true
        )
        TransferTargetRow(target = state.target, type = state.transferType)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AmountInput(
                amountText = state.amountText,
                onAmountChange = onAmountChange,
                currency = state.currency,
                onCurrencySelected = onCurrencySelected,
                focusRequester = focusRequester
            )
            Spacer(Modifier.height(16.dp))
            QuickAmountChips(onAdd = onQuickAdd)
            Spacer(Modifier.height(12.dp))
            PurposeChip(purpose = state.purpose, onSelected = onPurposeSelected)
            val errorRes = when (state.error) {
                TransferError.INSUFFICIENT_FUNDS -> R.string.transfer_insufficient_funds
                TransferError.CARD_NOT_FOUND -> R.string.transfer_card_not_found
                TransferError.CURRENCY_MISMATCH -> R.string.transfer_currency_mismatch
                TransferError.UNKNOWN -> R.string.transfer_save_error
                null -> when {
                    state.currencyMismatch -> R.string.transfer_currency_mismatch
                    state.insufficientFunds -> R.string.transfer_insufficient_funds
                    else -> null
                }
            }
            if (errorRes != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(errorRes),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        TransferBottomBar(
            cards = state.cards,
            selectedCard = state.sourceCard,
            onCardSelected = onCardSelected,
            enabled = state.canContinue,
            isLoading = state.isSaving,
            onContinueClick = onContinueClick
        )
    }
}
