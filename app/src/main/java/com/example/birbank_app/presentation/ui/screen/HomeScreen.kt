package com.example.birbank_app.presentation.ui.screen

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
import com.example.birbank_app.presentation.ui.components.CardSkeleton
import com.example.birbank_app.presentation.ui.components.CardsErrorMessage
import com.example.birbank_app.presentation.ui.components.CardsSection
import com.example.birbank_app.presentation.ui.components.CashbackChip
import com.example.birbank_app.presentation.ui.components.EdvChip
import com.example.birbank_app.presentation.ui.components.HomeQuickActionsRow
import com.example.birbank_app.presentation.ui.components.HomeService
import com.example.birbank_app.presentation.ui.components.HomeStories
import com.example.birbank_app.presentation.ui.components.HomeTopBar
import com.example.birbank_app.presentation.ui.components.LoansSection
import com.example.birbank_app.presentation.ui.components.MobileNumbersSection
import com.example.birbank_app.presentation.ui.components.ProductsServicesSection
import com.example.birbank_app.presentation.ui.components.SavingsSection
import com.example.birbank_app.presentation.ui.components.birMarketItems
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.HomeUiState
import com.example.birbank_app.presentation.viewmodel.HomeViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.presentation.ui.components.HomeQuickAction
import com.example.birbank_app.presentation.ui.components.WelcomeSection

@Composable
fun HomeRoute(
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
    onAddProductClick: () -> Unit = {},
    onOrderCardClick: () -> Unit = {},
    onCardClick: (cardId: String) -> Unit = {},
    onLoanClick: (loanId: String) -> Unit = {},
    onServiceClick: (HomeService) -> Unit = {},
    onQuickActionClick: (HomeQuickAction) -> Unit = {}
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
    ) {
        HomeTopBar()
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
                when {
                    state.isCardsLoading -> CardSkeleton()
                    state.hasError -> CardsErrorMessage()
                    state.cards.isEmpty() -> WelcomeSection(
                        onAddCardClick = onAddProductClick,
                        onOrderCardClick = onOrderCardClick
                    )
                    else -> CardsSection(
                        cards = state.cards,
                        onAddProductClick = onAddProductClick,
                        onCardClick = onCardClick
                    )
                }
            }
            fullWidthItem("savings", topPadding = 12.dp) { SavingsSection() }
            if (state.loans.isNotEmpty()) {
                fullWidthItem("loans", topPadding = 12.dp) {
                    LoansSection(
                        loans = state.loans,
                        onLoanClick = onLoanClick
                    )
                }
            }
            fullWidthItem("mobile_numbers", topPadding = 12.dp) {
                MobileNumbersSection(numbers = state.mobileNumbers)
            }
            fullWidthItem("products_services", topPadding = 12.dp) {
                ProductsServicesSection(onServiceClick = onServiceClick)
            }
            if (state.isProductsLoading || state.products.isNotEmpty()) {
                birMarketItems(
                    isLoading = state.isProductsLoading,
                    products = state.products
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
