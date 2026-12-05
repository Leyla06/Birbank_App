package com.example.birbank_app.presentation.screen.edv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun EdvHistoryRoute(
    onBackClick: () -> Unit,
    viewModel: EdvViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    EdvHistoryScreen(state = state, onBackClick = onBackClick)
}

@Composable
fun EdvHistoryScreen(state: EdvUiState, onBackClick: () -> Unit) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                EdvBackButton(onClick = onBackClick)
            }
            Text(
                text = stringResource(R.string.edv_payment_history),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        when (val receipts = state.receipts) {
            UiState.Idle, UiState.Loading ->
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp)
                )

            is UiState.Error -> Text(
                text = stringResource(receipts.message),
                color = colors.textSecondary,
                modifier = Modifier.padding(16.dp)
            )

            is UiState.Success -> if (receipts.data.isEmpty()) {
                Text(
                    text = stringResource(R.string.edv_no_receipts),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    items(receipts.data, key = { it.id }) { receipt ->
                        EdvReceiptRow(
                            receipt = receipt,
                            amountsVisible = true,
                            timePattern = "dd.MM.yyyy, HH:mm"
                        )
                    }
                }
            }
        }
    }
}