package com.example.birbank_app.presentation.screen.cards

import android.util.Log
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
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.presentation.components.BlockCardBottomSheet
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.components.transactionHistoryItems

@Composable
fun CardDetailsRoute(
    onBackClick: () -> Unit = {},
    onActionClick: (CardAction) -> Unit = {},
    viewModel: CardDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(state.action) {
        val action = state.action
        if (action is UiState.Error) {
            Toast.makeText(context, action.message, Toast.LENGTH_SHORT).show()
            viewModel.onActionConsumed()
        }
    }
    val currentCard = state.card.dataOrNull
    val guardedAction: (CardAction) -> Unit = { action ->
        when (action) {
            CardAction.RENAME -> viewModel.onRenameClick()
            CardAction.BLOCK_CARD, CardAction.UNBLOCK_CARD -> viewModel.onBlockClick()
            else -> {
                if (currentCard?.isBlocked == true) {
                    Toast.makeText(context, R.string.card_blocked_operation_error, Toast.LENGTH_SHORT).show()
                } else {
                    onActionClick(action)
                }
            }
        }
    }
    Log.d("CardStatus", "Kart bloklanıb: ${currentCard?.isBlocked}")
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
        onActionClick = { guardedAction(it) },
        onReceiveTransfersChange = viewModel::onReceiveTransfersChange,
        onRenameDismiss = viewModel::onRenameDismiss,
        onRenameConfirm = viewModel::onRenameConfirm,
        onBlockConfirm = viewModel::onBlockConfirm,
        onBlockDismiss = viewModel::onBlockDismiss
    )
}

@Composable
fun CardDetailsScreen(
    state: CardDetailsUiState,
    onBackClick: () -> Unit = {},
    onToggleBalance: () -> Unit = {},
    onCardClick: () -> Unit = {},
    onToggleCvv: () -> Unit = {},
    onCopy: (String) -> Unit = {},
    onActionClick: (CardAction) -> Unit = {},
    onReceiveTransfersChange: (Boolean) -> Unit = {},
    onRenameDismiss: () -> Unit = {},
    onRenameConfirm: (String) -> Unit = {},
    onBlockConfirm: () -> Unit = {},
    onBlockDismiss: () -> Unit = {}
) {
    val colors = BirTheme.colors
    val card = state.card.dataOrNull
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
                    when (val cardState = state.card) {
                        UiState.Idle, UiState.Loading -> CardPlaceholder()
                        is UiState.Error -> Text(
                            text = stringResource(R.string.card_load_error),
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(32.dp)
                        )
                        is UiState.Success -> FlippableCard(
                            card = cardState.data,
                            details = state.details,
                            isFlipped = state.isFlipped,
                            isCvvVisible = state.isCvvVisible,
                            onFlip = onCardClick,
                            onRenameClick = { onActionClick(CardAction.RENAME) },
                            onCopy = onCopy,
                            onToggleCvv = onToggleCvv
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
                    CardQuickActionsRow(onActionClick = onActionClick)
                }
                if (state.isFlipped) {
                    cardSettingsItems(
                        isBlocked = card.isBlocked,
                        receiveTransfersEnabled = card.receiveTransfersEnabled,
                        onActionClick = onActionClick,
                        onReceiveTransfersChange = onReceiveTransfersChange
                    )
                } else {
                    when (val transactions = state.transactions) {
                        is UiState.Error -> item(key = "transactions_error") {
                            Text(
                                text = stringResource(R.string.history_load_error),
                                fontSize = 14.sp,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        else -> transactionHistoryItems(
                            isLoading = transactions is UiState.Idle ||
                                    transactions is UiState.Loading,
                            months = transactions.dataOrNull.orEmpty()
                        )
                    }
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
    if (state.showBlockSheet && card != null) {
        BlockCardBottomSheet(
            isCurrentlyBlocked = card.isBlocked,
            isLoading = state.isBlockUpdating,
            onConfirm = onBlockConfirm,
            onDismiss = onBlockDismiss
        )
    }
}