package com.example.birbank_app.presentation.screen.auth.biometric

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.birbank_app.core.UiState
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun BiometricRoute(
    onFinished: () -> Unit,
    viewModel: BiometricViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val authenticator = remember(context) { BiometricAuthenticator(context) }
    LaunchedEffect(state.result) {
        when (val result = state.result) {
            is UiState.Success -> {
                onFinished()
                viewModel.onResultConsumed()
            }
            is UiState.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                viewModel.onResultConsumed()
            }
            else -> Unit
        }
    }
    BiometricScreen(
        onActivateClick = { authenticator.authenticate(onSuccess = viewModel::onActivated) },
        onSkipClick = viewModel::onSkip
    )
}

@Composable
fun BiometricScreen(
    onActivateClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    val colors = BirTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onSkipClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(24.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.close),
                contentDescription = "Bağla",
                tint = colors.textPrimary
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .offset(y = (-40).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.chip),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.fingerprint),
                    contentDescription = "Barmaq izi",
                    tint = colors.brand,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.fingerprint_text),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.fingerprint_text2),
                fontSize = 15.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onActivateClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                )
            ) {
                Text(
                    text = stringResource(R.string.activate_fingerprint),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBrand
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onSkipClick) {
                Text(
                    text = stringResource(R.string.skip),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.brand
                )
            }
        }
    }
}