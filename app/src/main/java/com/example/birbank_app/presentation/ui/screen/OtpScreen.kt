package com.example.birbank_app.presentation.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.viewmodel.OTP_LENGTH
import com.example.birbank_app.presentation.viewmodel.OtpEvent
import com.example.birbank_app.presentation.viewmodel.OtpUiState
import com.example.birbank_app.presentation.viewmodel.OtpViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@Composable
fun OtpRoute(
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: OtpViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                OtpEvent.Success -> onSuccess()
                OtpEvent.WrongCode ->
                    Toast.makeText(context, "Səhv kod!", Toast.LENGTH_LONG).show()
            }
        }
    }

    OtpScreen(
        state = state,
        onOtpChange = viewModel::onOtpChange,
        onResendClick = viewModel::onResendClick,
        onBackClick = onBackClick
    )
}

@Composable
fun OtpScreen(
    state: OtpUiState,
    onOtpChange: (String) -> Unit,
    onResendClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val colors = BirTheme.colors
    val background = MaterialTheme.colorScheme.background
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .systemBarsPadding()
            .padding(18.dp)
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
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.confirm_num),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                lineHeight = 30.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${state.maskedPhone} nömrəsinə göndərilən kodu daxil edin. Kod 3 dəqiqə ərzində keçərlidir.",
                fontSize = 16.sp,
                color = colors.textPrimary,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(64.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { focusRequester.requestFocus() },
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = state.otp,
                    onValueChange = onOtpChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .alpha(0f)
                        .focusRequester(focusRequester)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until OTP_LENGTH) {
                        val char = state.otp.getOrNull(i)?.toString() ?: ""
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(48.dp)
                        ) {
                            Text(
                                text = char,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(
                                thickness = 2.dp,
                                color = if (char.isNotEmpty()) colors.textPrimary else colors.outline
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (state.timeLeft > 0) {
                    val minutes = state.timeLeft / 60
                    val seconds = state.timeLeft % 60
                    Text(
                        text = "Kodu yenidən göndərin: ${String.format("%02d:%02d", minutes, seconds)}",
                        fontSize = 16.sp,
                        color = colors.textSecondary
                    )
                } else {
                    TextButton(onClick = onResendClick) {
                        Text(
                            text = stringResource(R.string.send_again_code),
                            color = colors.brand,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.brand)
            }
        }
    }
}