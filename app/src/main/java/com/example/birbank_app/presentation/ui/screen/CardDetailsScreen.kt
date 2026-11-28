package com.example.birbank_app.presentation.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.presentation.ui.components.CardAction
import com.example.birbank_app.presentation.ui.components.CardBalance
import com.example.birbank_app.presentation.ui.components.CardDetailsTopBar
import com.example.birbank_app.presentation.ui.components.CardPlaceholder
import com.example.birbank_app.presentation.ui.components.CardQuickActionsRow
import com.example.birbank_app.presentation.ui.components.FlippableCard
import com.example.birbank_app.presentation.ui.components.RenameCardDialog
import com.example.birbank_app.presentation.ui.components.cardSettingsItems
import com.example.birbank_app.presentation.ui.components.transactionHistoryItems
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.CardDetailsEvent
import com.example.birbank_app.presentation.viewmodel.CardDetailsUiState
import com.example.birbank_app.presentation.viewmodel.CardDetailsViewModel

@Composable
fun CardDetailsRoute(
    onBackClick: () -> Unit,
    onActionClick: (CardAction) -> Unit = {},
    viewModel: CardDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CardDetailsEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    CardDetailsScreen(
        state = state,
        onBackClick = onBackClick,
        onToggleBalance = viewModel::onToggleBalance,
        onCardClick = viewModel::onCardClick,
        onToggleCvv = viewModel::onToggleCvv,
        onCopy = { text ->
            clipboard.setText(AnnotatedString(text))
            Toast.makeText(context, R.string.card_copied, Toast.LENGTH_SHORT).show()
        },
        onActionClick = { action ->
            when (action) {
                CardAction.RENAME -> viewModel.onRenameClick()
                else -> onActionClick(action)
            }
        },
        onReceiveTransfersChange = viewModel::onReceiveTransfersChange,
        onRenameDismiss = viewModel::onRenameDismiss,
        onRenameConfirm = viewModel::onRenameConfirm
    )
}

@Composable
fun CardDetailsScreen(
    state: CardDetailsUiState,
    onBackClick: () -> Unit,
    onToggleBalance: () -> Unit,
    onCardClick: () -> Unit,
    onToggleCvv: () -> Unit,
    onCopy: (String) -> Unit,
    onActionClick: (CardAction) -> Unit,
    onReceiveTransfersChange: (Boolean) -> Unit,
    onRenameDismiss: () -> Unit,
    onRenameConfirm: (String) -> Unit
) {
    val colors = BirTheme.colors
    val card = state.card

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        CardDetailsTopBar(
            isBalanceHidden = state.isBalanceHidden,
            onBackClick = onBackClick,
            onToggleBalance = onToggleBalance,
            onSendClick = { onActionClick(CardAction.SEND) }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        card != null -> FlippableCard(
                            card = card,
                            details = state.details,
                            isFlipped = state.isFlipped,
                            isCvvVisible = state.isCvvVisible,
                            onFlip = onCardClick,
                            onRenameClick = { onActionClick(CardAction.RENAME) },
                            onCopy = onCopy,
                            onToggleCvv = onToggleCvv
                        )
                        state.isCardLoading -> CardPlaceholder()
                        else -> Text(
                            text = stringResource(R.string.card_load_error),
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                }
            }

            if (card != null) {
                item(key = "balance") {
                    Spacer(Modifier.height(20.dp))
                    CardBalance(
                        balance = card.balance,
                        currency = card.currency,
                        isHidden = state.isBalanceHidden
                    )
                }
                item(key = "actions") {
                    Spacer(Modifier.height(20.dp))
                    CardQuickActionsRow (onActionClick = onActionClick)
                }
                if (state.isFlipped) {
                    cardSettingsItems(
                        receiveTransfersEnabled = card.receiveTransfersEnabled,
                        onActionClick = onActionClick,
                        onReceiveTransfersChange = onReceiveTransfersChange
                    )
                } else {
                    transactionHistoryItems(
                        isLoading = state.isTransactionsLoading,
                        months = state.months
                    )
                }
            }
        }
    }

    if (state.showRenameDialog && card != null) {
        RenameCardDialog(
            initialName = card.name,
            onDismiss = onRenameDismiss,
            onConfirm = onRenameConfirm
        )
    }
}