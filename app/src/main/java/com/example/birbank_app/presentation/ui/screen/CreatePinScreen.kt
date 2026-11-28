package com.example.birbank_app.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.presentation.ui.components.PinBackspaceKey
import com.example.birbank_app.presentation.ui.components.PinDots
import com.example.birbank_app.presentation.ui.components.PinKeypad
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.CreatePinEvent
import com.example.birbank_app.presentation.viewmodel.CreatePinUiState
import com.example.birbank_app.presentation.viewmodel.CreatePinViewModel
import com.example.birbank_app.presentation.viewmodel.PIN_LENGTH


@Composable
fun CreatePinRoute(
    onPinCreated: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: CreatePinViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CreatePinEvent.PinCreated -> onPinCreated()
            }
        }
    }
    CreatePinScreen(
        state = state,
        onNumberClick = viewModel::onNumberClick,
        onBackspaceClick = viewModel::onBackspaceClick,
        onBackClick = onBackClick
    )
}

@Composable
fun CreatePinScreen(
    state: CreatePinUiState,
    onNumberClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val colors = BirTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.offset(x = (-12).dp)
            ) {
                Icon(
                    painterResource(R.drawable.back),
                    contentDescription = "Back",
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.pin_text1),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.pin_text2),
                fontSize = 14.sp,
                color = colors.textSecondary,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            if (state.isConfirmStep) {
                Text(
                    text = stringResource(R.string.confirm_pin),
                    fontSize = 15.sp,
                    color = colors.textSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.CenterHorizontally)
                        .padding(bottom = 16.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }
            PinDots(length = PIN_LENGTH, filledCount = state.enteredCount)
        }
        PinKeypad(
            onNumberClick = onNumberClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            bottomRight = { PinBackspaceKey(onClick = onBackspaceClick) }
        )
    }
}