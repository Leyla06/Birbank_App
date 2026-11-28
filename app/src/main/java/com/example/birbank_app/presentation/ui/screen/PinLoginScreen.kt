package com.example.birbank_app.presentation.ui.screen

import android.widget.Toast
import androidx.compose.foundation.Image
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.birbank_app.presentation.utils.BiometricAuthenticator
import com.example.birbank_app.presentation.viewmodel.PIN_LENGTH
import com.example.birbank_app.presentation.viewmodel.PinLoginEvent
import com.example.birbank_app.presentation.viewmodel.PinLoginUiState
import com.example.birbank_app.presentation.viewmodel.PinLoginViewModel

@Composable
fun PinLoginRoute(
    onSuccess: (phone: String) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: PinLoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val authenticator = remember(context) { BiometricAuthenticator(context) }

    val authenticate = remember(authenticator, viewModel) {
        {
            authenticator.authenticate(
                showSuccessToast = false,
                onSuccess = viewModel::onBiometricSuccess
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PinLoginEvent.Success -> onSuccess(event.phone)
                PinLoginEvent.TooManyAttempts -> {
                    Toast.makeText(context, context.getString(R.string.pin_locked), Toast.LENGTH_LONG).show()
                    onLoggedOut()
                }
                PinLoginEvent.LoggedOut -> onLoggedOut()
            }
        }
    }

    LaunchedEffect(state.biometricEnabled) {
        if (state.biometricEnabled) authenticate()
    }

    PinLoginScreen(
        state = state,
        onNumberClick = viewModel::onNumberClick,
        onBackspaceClick = viewModel::onBackspaceClick,
        onBiometricClick = { authenticate() },
        onForgotPinClick = viewModel::onForgotPinClick
    )
}

@Composable
fun PinLoginScreen(
    state: PinLoginUiState,
    onNumberClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onBiometricClick: () -> Unit,
    onForgotPinClick: () -> Unit
) {
    val colors = BirTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.birbank_full_color),
                contentDescription = "Birbank",
                contentScale = ContentScale.Fit,
                modifier = Modifier.width(140.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Icon(
                painter = painterResource(R.drawable.person_round),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(76.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(state.greeting.textRes),
                fontSize = 16.sp,
                color = colors.textSecondary
            )
            if (state.fullName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.fullName.uppercase(Locale.forLanguageTag("az")),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(64.dp))
            PinDots(length = PIN_LENGTH, filledCount = state.enteredCount)
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.height(24.dp), contentAlignment = Alignment.Center) {
                state.remainingAttempts?.let { remaining ->
                    Text(
                        text = stringResource(R.string.pin_wrong_attempts, remaining),
                        fontSize = 14.sp,
                        color = colors.brand
                    )
                }
            }
        }

        PinKeypad(
            onNumberClick = onNumberClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            bottomLeft = {
                TextButton(onClick = onForgotPinClick) {
                    Text(
                        text = stringResource(R.string.cant_login),
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            },
            bottomRight = {
                when {
                    state.enteredCount > 0 -> PinBackspaceKey(onClick = onBackspaceClick)
                    state.biometricEnabled -> IconButton(onClick = onBiometricClick) {
                        Icon(
                            painter = painterResource(R.drawable.fingerprint),
                            contentDescription = "Barmaq izi",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        )
    }
}
