package com.example.birbank_app.presentation.screen.transfers

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.PhoneTransferMethod
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.screen.payments.PaymentsAction
import com.example.birbank_app.presentation.screen.payments.PaymentsSectionTitle
import com.example.birbank_app.presentation.screen.payments.TransferMethodsList
import com.example.birbank_app.presentation.screen.payments.TransferTypeChip
import com.example.birbank_app.presentation.screen.payments.toUi
import com.example.birbank_app.presentation.screen.payments.transferTypes
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.domain.model.PhoneNumber.normalizePhone

@Composable
fun TransferRecipientRoute(
    onBackClick: () -> Unit,
    onTargetSelected: (target: String, type: TransferType) -> Unit,
    onActionClick: (PaymentsAction) -> Unit = {},
    viewModel: TransferRecipientViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasContactsPermission = granted }
    LaunchedEffect(state.selectedType, hasContactsPermission) {
        if (state.selectedType == TransferType.BY_PHONE) {
            if (hasContactsPermission) viewModel.loadContacts()
            else permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    TransferRecipientScreen(
        state = state,
        hasContactsPermission = hasContactsPermission,
        onBackClick = onBackClick,
        onTypeSelected = viewModel::onTypeSelected,
        onInputChange = viewModel::onInputChange,
        onContinue = { if (state.isInputValid) onTargetSelected(state.target, state.selectedType) },
        onRecipientClick = { recipient: Recipient -> onTargetSelected(recipient.target, recipient.type) },
        onActionClick = onActionClick,
        onRequestContactsPermission = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
        onContactClick = viewModel::onContactClick,
        onSheetDismiss = viewModel::onSheetDismiss,
        onContactMethodSelected = { _ ->
            state.selectedContact?.let { contact ->
                viewModel.onSheetDismiss()
                onTargetSelected(normalizePhone(contact.phone), TransferType.BY_PHONE)
            }
        }
    )
}

@Composable
fun TransferRecipientScreen(
    state: TransferRecipientUiState,
    hasContactsPermission: Boolean,
    onBackClick: () -> Unit,
    onTypeSelected: (TransferType) -> Unit,
    onInputChange: (String) -> Unit,
    onContinue: () -> Unit,
    onRecipientClick: (Recipient) -> Unit,
    onActionClick: (PaymentsAction) -> Unit,
    onRequestContactsPermission: () -> Unit,
    onContactClick: (Contact) -> Unit,
    onSheetDismiss: () -> Unit,
    onContactMethodSelected: (PhoneTransferMethod) -> Unit
) {
    val colors = BirTheme.colors
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        item {
            TransferTopBar(
                title = R.string.transfer_title,
                onBackClick = onBackClick,
                showInfo = true
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
        item {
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
        }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            TransferRecipientInput(
                value = state.input,
                onValueChange = onInputChange,
                type = state.selectedType.toUi(),
                focusRequester = focusRequester,
                onDone = onContinue,
                bank = state.bank
            )
        }
        item {
            state.bank?.let { bank ->
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = stringResource(R.string.transfer_country_and_bank),
                        fontSize = 14.sp,
                        color = BirTheme.colors.textSecondary
                    )
                    Text(
                        text = "${bank.country}, ${bank.name}",
                        fontSize = 16.sp,
                        color = BirTheme.colors.textPrimary
                    )
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
        item {
            FrequentRecipientsSection(
                recipients = state.recipients,
                onRecipientClick = onRecipientClick,
                onOwnAccountsClick = { onActionClick(PaymentsAction.TRANSFER_OWN_ACCOUNTS) }
            )
        }
        item { Spacer(Modifier.height(24.dp)) }
        if (state.selectedType == TransferType.BY_PHONE) {
            contactsSection(
                state = state.contacts,
                contacts = state.filteredContacts,
                hasPermission = hasContactsPermission,
                onContactClick = onContactClick,
                onRequestPermission = onRequestContactsPermission
            )
        } else {
            item { PaymentsSectionTitle(R.string.pay_other_options) }
            item { Spacer(Modifier.height(8.dp)) }
            item {
                Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                    TransferMethodsList(onActionClick = onActionClick)
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
    state.selectedContact?.let { contact ->
        ContactTransferSheet(
            contact = contact,
            onDismiss = onSheetDismiss,
            onMethodSelected = onContactMethodSelected
        )
    }
}