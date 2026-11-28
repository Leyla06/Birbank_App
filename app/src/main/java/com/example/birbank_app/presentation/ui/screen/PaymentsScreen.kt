package com.example.birbank_app.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.PaymentCategoryType
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.ui.components.CreateTemplateCard
import com.example.birbank_app.presentation.ui.components.PaymentCategoriesList
import com.example.birbank_app.presentation.ui.components.PaymentsAction
import com.example.birbank_app.presentation.ui.components.PaymentsSectionTitle
import com.example.birbank_app.presentation.ui.components.PaymentsTopBar
import com.example.birbank_app.presentation.ui.components.TransferMethodsList
import com.example.birbank_app.presentation.ui.components.TransfersCard
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.PaymentsUiState
import com.example.birbank_app.presentation.viewmodel.PaymentsViewModel

@Composable
fun PaymentsRoute(
    onActionClick: (PaymentsAction) -> Unit = {},
    onRecipientClick: (Recipient) -> Unit = {},
    onCategoryClick: (PaymentCategoryType) -> Unit = {},
    viewModel: PaymentsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PaymentsScreen(
        state = state,
        onTransferTypeSelected = viewModel::onTransferTypeSelected,
        onActionClick = onActionClick,
        onRecipientClick = onRecipientClick,
        onCategoryClick = onCategoryClick
    )
}

@Composable
fun PaymentsScreen(
    state: PaymentsUiState,
    onTransferTypeSelected: (TransferType) -> Unit,
    onActionClick: (PaymentsAction) -> Unit,
    onRecipientClick: (Recipient) -> Unit,
    onCategoryClick: (PaymentCategoryType) -> Unit
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
    ) {
        PaymentsTopBar(onActionClick = onActionClick)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "template") {
                CreateTemplateCard(onClick = { onActionClick(PaymentsAction.CREATE_TEMPLATE) })
            }
            item(key = "transfers") {
                Spacer(Modifier.height(24.dp))
                TransfersCard(
                    selectedType = state.selectedTransferType,
                    recipients = state.recipients,
                    onTypeSelected = onTransferTypeSelected,
                    onRecipientClick = onRecipientClick,
                    onActionClick = onActionClick
                )
            }
            item(key = "methods_title") {
                Spacer(Modifier.height(24.dp))
                PaymentsSectionTitle(R.string.pay_other_options)
                Spacer(Modifier.height(8.dp))
            }
            item(key = "methods") {
                Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                    TransferMethodsList(onActionClick = onActionClick)
                }
            }
            item(key = "payments_title") {
                Spacer(Modifier.height(24.dp))
                PaymentsSectionTitle(R.string.pay_payments)
                Spacer(Modifier.height(8.dp))
            }
            item(key = "categories") {
                Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                    PaymentCategoriesList(onCategoryClick = onCategoryClick)
                }
            }
        }
    }
}