package com.example.birbank_app.presentation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun HomeRoute(
    onProfileClick: () -> Unit = {},
    onAddProductClick: () -> Unit = {},
    onOrderCardClick: () -> Unit = {},
    onServiceClick: (HomeService) -> Unit = {},
    onCardClick: (cardId: String) -> Unit = {},
    onLoanClick: (loanId: String) -> Unit = {},
    onQuickActionClick: (HomeQuickAction) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onProfileClick = onProfileClick,
        onAddProductClick = onAddProductClick,
        onOrderCardClick = onOrderCardClick,
        onCardClick = onCardClick,
        onLoanClick = onLoanClick,
        onServiceClick = onServiceClick,
        onQuickActionClick = onQuickActionClick
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onProfileClick: () -> Unit = {},
    onAddProductClick: () -> Unit = {},
    onOrderCardClick: () -> Unit = {},
    onCardClick: (cardId: String) -> Unit = {},
    onLoanClick: (loanId: String) -> Unit = {},
    onServiceClick: (HomeService) -> Unit = {},
    onQuickActionClick: (HomeQuickAction) -> Unit = {}
) {
    val colors = BirTheme.colors
    val loans = state.loans.dataOrNull.orEmpty()
    val mobileNumbers = state.mobileNumbers.dataOrNull.orEmpty()
    val isProductsLoading = state.products is UiState.Loading
    val products = state.products.dataOrNull.orEmpty()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
    ) {
        HomeTopBar(onProfileClick = onProfileClick)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            fullWidthItem("stories", topPadding = 0.dp) { HomeStories() }
            fullWidthItem("edv_and_cashback") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EdvChip(onClick = {})
                    CashbackChip(onClick = {})
                }
            }
            fullWidthItem("quick_actions", topPadding = 4.dp) {
                HomeQuickActionsRow(onActionClick = onQuickActionClick)
            }
            fullWidthItem("cards", topPadding = 8.dp) {
                when (val cards = state.cards) {
                    UiState.Idle, UiState.Loading -> CardSkeleton()
                    is UiState.Error -> CardsErrorMessage()
                    is UiState.Success -> if (cards.data.isEmpty()) {
                        WelcomeSection(
                            onAddCardClick = onAddProductClick,
                            onOrderCardClick = onOrderCardClick
                        )
                    } else {
                        CardsSection(
                            cards = cards.data,
                            onAddProductClick = onAddProductClick,
                            onCardClick = onCardClick
                        )
                    }
                }
            }
            fullWidthItem("savings", topPadding = 12.dp) { SavingsSection() }
            if (loans.isNotEmpty()) {
                fullWidthItem("loans", topPadding = 12.dp) {
                    LoansSection(loans = loans, onLoanClick = onLoanClick)
                }
            }
            fullWidthItem("mobile_numbers", topPadding = 12.dp) {
                MobileNumbersSection(numbers = mobileNumbers)
            }
            fullWidthItem("products_services", topPadding = 12.dp) {
                ProductsServicesSection(onServiceClick = onServiceClick)
            }
            if (isProductsLoading || products.isNotEmpty()) {
                birMarketItems(
                    isLoading = isProductsLoading,
                    products = products
                )
            }
        }
    }
}

private fun LazyGridScope.fullWidthItem(
    key: String,
    topPadding: Dp = 12.dp,
    content: @Composable () -> Unit
) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) {
        Box(modifier = Modifier.padding(top = topPadding)) { content() }
    }
}