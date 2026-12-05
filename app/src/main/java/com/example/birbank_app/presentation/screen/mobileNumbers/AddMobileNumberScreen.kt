package com.example.birbank_app.presentation.screen.mobilenumbers

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.PhoneNumber
import com.example.birbank_app.presentation.components.BirPrimaryButton
import com.example.birbank_app.presentation.components.BirTextField
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun AddMobileNumberRoute(
    onBackClick: () -> Unit,
    onAdded: () -> Unit,
    viewModel: AddMobileNumberViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.result) {
        when (val result = state.result) {
            is UiState.Success -> {
                onAdded()
                viewModel.onResultConsumed()
            }
            is UiState.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                viewModel.onResultConsumed()
            }
            else -> Unit
        }
    }
    AddMobileNumberScreen(
        state = state,
        onBackClick = onBackClick,
        onNumberChange = viewModel::onNumberChange,
        onNameChange = viewModel::onNameChange,
        onContinueClick = viewModel::onContinueClick
    )
}

@Composable
fun AddMobileNumberScreen(
    state: AddMobileNumberUiState,
    onBackClick: () -> Unit,
    onNumberChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onContinueClick: () -> Unit
) {
    val colors = BirTheme.colors
    val focusManager = LocalFocusManager.current
    val numberFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { numberFocus.requestFocus() }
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
            text = stringResource(R.string.add_number_title),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BirTextField(
                value = state.number,
                onValueChange = onNumberChange,
                label = stringResource(R.string.add_number_phone_label),
                prefix = PhoneNumber.COUNTRY_CODE,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Next) }
                ),
                modifier = Modifier.focusRequester(numberFocus)
            )
            BirTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.add_number_name_label),
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onContinueClick() })
            )
        }
        Spacer(Modifier.weight(1f))
        TermsText()
        BirPrimaryButton(
            text = stringResource(R.string.add_number_continue),
            onClick = onContinueClick,
            enabled = state.canContinue,
            isLoading = state.isLoading
        )
    }
}

@Composable
private fun TermsText() {
    val colors = BirTheme.colors
    val link = stringResource(R.string.add_number_terms_link)
    val full = stringResource(R.string.add_number_terms, link)
    val text = remember(full, link, colors.brand) {
        buildAnnotatedString {
            append(full)
            val start = full.indexOf(link)
            if (start >= 0) {
                addStyle(
                    SpanStyle(color = colors.brand, textDecoration = TextDecoration.Underline),
                    start,
                    start + link.length
                )
            }
        }
    }
    Text(
        text = text,
        color = colors.textSecondary,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}