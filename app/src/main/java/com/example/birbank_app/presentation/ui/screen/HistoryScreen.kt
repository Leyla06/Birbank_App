package com.example.birbank_app.presentation.ui.screen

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.presentation.ui.components.HistoryTypeFilter
import com.example.birbank_app.presentation.ui.components.HistoryFilters
import com.example.birbank_app.presentation.ui.components.HistoryTopBar
import com.example.birbank_app.presentation.ui.components.transactionHistoryItems
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.HistoryUiState
import com.example.birbank_app.presentation.viewmodel.HistoryViewModel

@Composable
fun HistoryRoute(
    onBackClick: () -> Unit,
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
    onBackClick: () -> Unit,
    onTypeSelected: (HistoryTypeFilter) -> Unit,
    onCardSelected: (String?) -> Unit
) {
    val colors = BirTheme.colors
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
                    cardOptions = state.cardOptions,
                    onTypeSelected = onTypeSelected,
                    onCardSelected = onCardSelected
                )
            }
            if (state.hasError) {
                item(key = "error") {
                    Text(
                        text = stringResource(R.string.history_load_error),
                        fontSize = 14.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                transactionHistoryItems(
                    isLoading = state.isLoading,
                    months = state.months,
                    titleRes = null,
                    showCardTag = state.cardOptions.size > 1
                )
            }
        }
    }
}