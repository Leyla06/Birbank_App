package com.example.birbank_app.presentation.screen.more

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.presentation.screen.cards.AddCardSheet
import com.example.birbank_app.presentation.screen.cards.LinkCardMode
import com.example.birbank_app.presentation.screen.loan.LoanSheet
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun MoreRoute(
    onActionClick: (MoreAction) -> Unit = {},
    onLinkCardClick: (LinkCardMode) -> Unit = {},
    viewModel: MoreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLoanSheet by remember { mutableStateOf(false) }
    var showAddCardSheet by remember { mutableStateOf(false) }
    MoreScreen(
        state = state,
        onTabSelected = viewModel::onTabSelected,
        onActionClick = onActionClick,
        onProductClick = { if (it == BankProductType.LOANS) showLoanSheet = true
        else if (it == BankProductType.CARDS) showAddCardSheet = true}
    )
    if (showLoanSheet) {
        LoanSheet(
            onDismiss = { showLoanSheet = false },
            onGetClick = {
                showLoanSheet = false
                onActionClick(MoreAction.CASH_LOAN)
            }
        )
    }
    if (showAddCardSheet) {
        AddCardSheet(
            onDismiss = { showAddCardSheet = false },
            onSelect = { mode ->
                showAddCardSheet = false
                onLinkCardClick(mode)
            }
        )
    }
}

@Composable
fun MoreScreen(
    state: MoreUiState,
    onTabSelected: (BankProductType) -> Unit,
    onActionClick: (MoreAction) -> Unit,
    onProductClick: (BankProductType) -> Unit
) {
    val colors = BirTheme.colors
    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 60
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
    ) {
        MoreTopBar(collapsed = collapsed)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "title") { MoreTitle() }
            item(key = "branches_label") {
                Spacer(Modifier.height(12.dp))
                MoreSectionLabel(R.string.more_branches_atms)
                Spacer(Modifier.height(8.dp))
            }
            item(key = "branches_card") { BranchesCard(onActionClick = onActionClick) }
            item(key = "exchange") {
                Spacer(Modifier.height(16.dp))
                ExchangeMoneyRow(onClick = { onActionClick(MoreAction.EXCHANGE_MONEY) })
            }
            item(key = "products") {
                Spacer(Modifier.height(24.dp))
                OrderProductsSection(
                    selectedTab = state.selectedTab,
                    onTabSelected = onTabSelected,
                    onProductClick = onProductClick
                )
            }
            item(key = "services_label") {
                Spacer(Modifier.height(24.dp))
                MoreSectionLabel(R.string.more_services)
                Spacer(Modifier.height(4.dp))
            }
            item(key = "services") {
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    MoreServicesList(onActionClick = onActionClick)
                }
            }
        }
    }
}