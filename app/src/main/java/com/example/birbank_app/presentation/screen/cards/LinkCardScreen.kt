package com.example.birbank_app.presentation.screen.cards

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.presentation.components.BirPrimaryButton
import com.example.birbank_app.presentation.components.BirTextField
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.CardNumberVisualTransformation
import com.example.birbank_app.presentation.utils.ExpiryVisualTransformation

@Composable
fun LinkCardRoute(
    onBackClick: () -> Unit,
    onCardAdded: () -> Unit,
    viewModel: LinkCardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.result) {
        when (val result = state.result) {
            is UiState.Success -> {
                onCardAdded()
                viewModel.onResultConsumed()
            }
            is UiState.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                viewModel.onResultConsumed()
            }
            else -> Unit
        }
    }
    LinkCardScreen(
        state = state,
        onBackClick = onBackClick,
        onNumberChange = viewModel::onNumberChange,
        onExpiryChange = viewModel::onExpiryChange,
        onCvvChange = viewModel::onCvvChange,
        onContinueClick = viewModel::onContinueClick
    )
}

@Composable
fun LinkCardScreen(
    state: LinkCardUiState,
    onBackClick: () -> Unit,
    onNumberChange: (String) -> Unit,
    onExpiryChange: (String) -> Unit,
    onCvvChange: (String) -> Unit,
    onContinueClick: () -> Unit
) {
    val colors = BirTheme.colors
    val focusManager = LocalFocusManager.current
    val numberFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { numberFocus.requestFocus() }
    val moveNext = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.add_number_back),
                tint = colors.textPrimary
            )
        }
        Text(
            text = stringResource(state.mode.title),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.link_card_details_hint),
                    fontSize = 15.sp,
                    color = colors.textPrimary
                )
                BirTextField(
                    value = state.number,
                    onValueChange = onNumberChange,
                    label = stringResource(R.string.link_card_number),
                    containerColor = colors.chip,
                    enabled = !state.isLoading,
                    visualTransformation = CardNumberVisualTransformation(),
                    errorText = if (state.showNumberError) {
                        stringResource(R.string.link_card_invalid_number)
                    } else null,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CropFree,
                            contentDescription = stringResource(R.string.link_card_scan),
                            tint = colors.textSecondary
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = moveNext,
                    modifier = Modifier.focusRequester(numberFocus)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BirTextField(
                        value = state.expiry,
                        onValueChange = onExpiryChange,
                        label = stringResource(R.string.link_card_expiry),
                        containerColor = colors.chip,
                        enabled = !state.isLoading,
                        visualTransformation = ExpiryVisualTransformation(),
                        errorText = if (state.showExpiryError) {
                            stringResource(R.string.link_card_invalid_expiry)
                        } else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = moveNext,
                        modifier = Modifier.weight(1f)
                    )
                    BirTextField(
                        value = state.cvv,
                        onValueChange = onCvvChange,
                        label = stringResource(R.string.link_card_cvv),
                        containerColor = colors.chip,
                        enabled = !state.isLoading,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { onContinueClick() }),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        BirPrimaryButton(
            text = stringResource(R.string.link_card_continue),
            onClick = onContinueClick,
            enabled = state.canContinue,
            isLoading = state.isLoading
        )
    }
}