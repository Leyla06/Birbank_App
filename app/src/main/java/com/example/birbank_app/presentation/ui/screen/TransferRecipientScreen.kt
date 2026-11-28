package com.example.birbank_app.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.ui.components.FrequentRecipientsSection
import com.example.birbank_app.presentation.ui.components.PaymentsAction
import com.example.birbank_app.presentation.ui.components.PaymentsSectionTitle
import com.example.birbank_app.presentation.ui.components.TransferMethodsList
import com.example.birbank_app.presentation.ui.components.TransferRecipientInput
import com.example.birbank_app.presentation.ui.components.TransferTopBar
import com.example.birbank_app.presentation.ui.components.TransferTypeChip
import com.example.birbank_app.presentation.ui.components.toUi
import com.example.birbank_app.presentation.ui.components.transferTypes
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.TransferRecipientUiState
import com.example.birbank_app.presentation.viewmodel.TransferRecipientViewModel

@Composable
fun TransferRecipientRoute(
    onBackClick: () -> Unit,
    onTargetSelected: (target: String, type: TransferType) -> Unit,
    onActionClick: (PaymentsAction) -> Unit = {},
    viewModel: TransferRecipientViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TransferRecipientScreen(
        state = state,
        onBackClick = onBackClick,
        onTypeSelected = viewModel::onTypeSelected,
        onInputChange = viewModel::onInputChange,
        onContinue = { if (state.isInputValid) onTargetSelected(state.input, state.selectedType) },
        onRecipientClick = { recipient: Recipient -> onTargetSelected(recipient.target, recipient.type) },
        onActionClick = onActionClick
    )
}

@Composable
fun TransferRecipientScreen(
    state: TransferRecipientUiState,
    onBackClick: () -> Unit,
    onTypeSelected: (TransferType) -> Unit,
    onInputChange: (String) -> Unit,
    onContinue: () -> Unit,
    onRecipientClick: (Recipient) -> Unit,
    onActionClick: (PaymentsAction) -> Unit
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
            .verticalScroll(rememberScrollState())
    ) {
        TransferTopBar(
            title = R.string.transfer_title,
            onBackClick = onBackClick,
            showInfo = true
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            transferTypes.forEach { item ->
                TransferTypeChip(
                    item = item,
                    selected = item.type == state.selectedType,
                    onClick = { onTypeSelected(item.type) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        TransferRecipientInput(
            value = state.input,
            onValueChange = onInputChange,
            type = state.selectedType.toUi(),
            focusRequester = focusRequester,
            onDone = onContinue
        )
        Spacer(Modifier.height(24.dp))
        FrequentRecipientsSection(
            recipients = state.recipients,
            onRecipientClick = onRecipientClick,
            onOwnAccountsClick = { onActionClick(PaymentsAction.TRANSFER_OWN_ACCOUNTS) }
        )
        Spacer(Modifier.height(24.dp))
        PaymentsSectionTitle(R.string.pay_other_options)
        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.padding(horizontal = 4.dp)) {
            TransferMethodsList(onActionClick = onActionClick)
        }
        Spacer(Modifier.height(24.dp))
    }
}