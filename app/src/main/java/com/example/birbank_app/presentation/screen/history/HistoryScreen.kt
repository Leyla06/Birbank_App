package com.example.birbank_app.presentation.screen.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.components.transactionHistoryItems

@Composable
fun HistoryRoute(
    onBackClick: () -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        onBackClick = onBackClick,
        onTypeSelected = viewModel::onTypeSelected,
        onCardSelected = viewModel::onCardSelected
    )
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBackClick: () -> Unit = {},
    onTypeSelected: (HistoryTypeFilter) -> Unit = {},
    onCardSelected: (String?) -> Unit = {}
) {
    val colors = BirTheme.colors
    val cardOptions = remember(state.transactions) { state.cardOptions }
    val months = remember(state.transactions, state.typeFilter, state.cardFilter) { state.months }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HistoryTopBar(onBackClick = onBackClick)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "filters") {
                HistoryFilters(
                    typeFilter = state.typeFilter,
                    cardFilter = state.cardFilter,
                    cardOptions = cardOptions,
                    onTypeSelected = onTypeSelected,
                    onCardSelected = onCardSelected
                )
            }
            when (state.transactions) {
                is UiState.Error -> item(key = "error") {
                    Text(
                        text = stringResource(R.string.history_load_error),
                        fontSize = 14.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                else -> transactionHistoryItems(
                    isLoading = state.transactions is UiState.Idle ||
                            state.transactions is UiState.Loading,
                    months = months,
                    titleRes = null,
                    showCardTag = cardOptions.size > 1
                )
            }
        }
    }
}