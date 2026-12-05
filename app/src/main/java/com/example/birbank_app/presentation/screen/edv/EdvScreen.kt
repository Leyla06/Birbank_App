package com.example.birbank_app.presentation.screen.edv

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun EdvRoute(
    onBackClick: () -> Unit,
    onTransfersClick: () -> Unit,
    onPaymentsClick: () -> Unit,
    onAddReceiptClick: () -> Unit,
    onHistoryClick: () -> Unit,
    viewModel: EdvViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.actionError) {
        state.actionError?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onErrorShown()
        }
    }
    EdvScreen(
        state = state,
        onBackClick = onBackClick,
        onToggleAmounts = viewModel::toggleAmounts,
        onTransfersClick = onTransfersClick,
        onPaymentsClick = onPaymentsClick,
        onAddReceiptClick = onAddReceiptClick,
        onHistoryClick = onHistoryClick,
        onAutoAddChanged = viewModel::onAutoAddChanged,
        onFiscalIdSaved = viewModel::onFiscalIdSaved,
        onHideOnHomeChanged = viewModel::onHideOnHomeChanged,
        onLogOut = {
            viewModel.logOut()
            onBackClick()
        }
    )
}

@Composable
fun EdvScreen(
    state: EdvUiState,
    onBackClick: () -> Unit,
    onToggleAmounts: () -> Unit,
    onTransfersClick: () -> Unit,
    onPaymentsClick: () -> Unit,
    onAddReceiptClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onAutoAddChanged: (Boolean) -> Unit,
    onFiscalIdSaved: (String) -> Unit,
    onHideOnHomeChanged: (Boolean) -> Unit,
    onLogOut: () -> Unit
) {
    val colors = BirTheme.colors
    val account = state.account.dataOrNull
    val visible = state.amountsVisible
    val receiptsLoaded = state.receipts is UiState.Success
    var showInfo by rememberSaveable { mutableStateOf(false) }
    var showFiscalId by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Row(modifier = Modifier.align(Alignment.CenterStart)) {
                EdvBackButton(onClick = onBackClick)
                IconButton(onClick = onToggleAmounts) {
                    Icon(
                        imageVector = if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = stringResource(R.string.edv_toggle_amounts),
                        tint = colors.textPrimary
                    )
                }
            }
            Text(
                text = stringResource(R.string.home_edv),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
            IconButton(onClick = { showInfo = true }, modifier = Modifier.align(Alignment.CenterEnd)) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.edv_info_title),
                    tint = colors.textPrimary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.edvicon),
                    contentDescription = null,
                    tint = colors.link,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (receiptsLoaded) state.balance.visibleMoney(visible) else "—",                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                val earned = if (receiptsLoaded) state.earnedLastMonth.visibleMoney(visible) else "—"
                Text(
                    text = stringResource(R.string.edv_earned_last_month, earned),
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
                if (state.account is UiState.Error || state.receipts is UiState.Error) {
                    Text(
                        text = stringResource(R.string.edv_load_error),
                        fontSize = 13.sp,
                        color = colors.brand,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EdvSquareButton(
                    label = stringResource(R.string.home_quick_transfers),
                    icon = Icons.Default.Payments,
                    onClick = onTransfersClick,
                    modifier = Modifier.weight(1f)
                )
                EdvSquareButton(
                    label = stringResource(R.string.home_quick_payments),
                    icon = Icons.Default.AccountBalanceWallet,
                    onClick = onPaymentsClick,
                    modifier = Modifier.weight(1f)
                )
                EdvSquareButton(
                    label = stringResource(R.string.edv_add_receipt),
                    icon = Icons.Default.QrCodeScanner,
                    onClick = onAddReceiptClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .padding(16.dp)
            ) {
                val pending = if (receiptsLoaded) state.pendingTotal.visibleMoney(visible) else "—"
                Text(
                    text = stringResource(R.string.edv_pending, pending),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.edv_recent_receipts),
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
                val latest = state.latestReceipt
                if (latest != null) {
                    EdvReceiptRow(receipt = latest, amountsVisible = visible)
                } else if (receiptsLoaded) {
                    Text(
                        text = stringResource(R.string.edv_no_receipts),
                        fontSize = 13.sp,
                        color = colors.brand,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                HorizontalDivider(color = colors.chip)
                Text(
                    text = stringResource(R.string.edv_payment_history),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.link,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onHistoryClick)
                        .padding(top = 12.dp)
                )
            }

            if (account != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                ) {
                    EdvSettingRow(
                        title = stringResource(R.string.edv_auto_add),
                        icon = Icons.Default.Autorenew,
                        onClick = { onAutoAddChanged(!account.autoAddReceipts) },
                        trailing = {
                            Switch(checked = account.autoAddReceipts, onCheckedChange = onAutoAddChanged)
                        }
                    )
                    EdvSettingRow(
                        title = stringResource(R.string.edv_fiscal_id),
                        subtitle = if (visible) account.fiscalId else HIDDEN_AMOUNT,
                        icon = Icons.Default.Edit,
                        onClick = { showFiscalId = true }
                    )
                    EdvSettingRow(
                        title = stringResource(R.string.edv_hide),
                        icon = Icons.Default.Visibility,
                        onClick = { onHideOnHomeChanged(!account.isHiddenOnHome) },
                    )
                    EdvSettingRow(
                        title = stringResource(R.string.edv_log_out),
                        icon = Icons.AutoMirrored.Filled.Logout,
                        onClick = onLogOut
                    )
                }
            }
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(stringResource(R.string.edv_info_title)) },
            text = { Text(stringResource(R.string.edv_info_text)) },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text(stringResource(R.string.edv_ok)) }
            }
        )
    }

    if (showFiscalId) {
        var fiscalId by remember { mutableStateOf(account?.fiscalId.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showFiscalId = false },
            title = { Text(stringResource(R.string.edv_fiscal_id)) },
            text = {
                OutlinedTextField(
                    value = fiscalId,
                    onValueChange = { fiscalId = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = fiscalId.isNotBlank(),
                    onClick = {
                        onFiscalIdSaved(fiscalId)
                        showFiscalId = false
                    }
                ) { Text(stringResource(R.string.edv_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showFiscalId = false }) {
                    Text(stringResource(R.string.edv_cancel))
                }
            }
        )
    }
}