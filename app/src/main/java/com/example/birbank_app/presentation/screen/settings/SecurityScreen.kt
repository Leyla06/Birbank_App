package com.example.birbank_app.presentation.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.PhonelinkLock
import androidx.compose.material.icons.outlined.Screenshot
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun SecurityRoute(
    onBackClick: () -> Unit = {},
    onActionClick: (SecurityAction) -> Unit = {},
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SecurityScreen(
        state = state,
        onBackClick = onBackClick,
        onActionClick = onActionClick,
        onBiometricChange = viewModel::onBiometricChange,
        onScreenshotsChange = viewModel::onScreenshotsChange
    )
}

@Composable
fun SecurityScreen(
    state: SecurityUiState,
    onBackClick: () -> Unit = {},
    onActionClick: (SecurityAction) -> Unit = {},
    onBiometricChange: (Boolean) -> Unit = {},
    onScreenshotsChange: (Boolean) -> Unit = {}
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SettingsHeader(title = stringResource(R.string.security_title), onBackClick = onBackClick)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Key) },
                title = stringResource(R.string.security_change_passcode),
                onClick = { onActionClick(SecurityAction.CHANGE_PASSCODE) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Fingerprint) },
                title = stringResource(R.string.security_fingerprint),
                onClick = { onBiometricChange(!state.biometricEnabled) },
                trailing = { SettingsSwitch(checked = state.biometricEnabled) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Screenshot) },
                title = stringResource(R.string.security_screenshots),
                onClick = { onScreenshotsChange(!state.screenshotsAllowed) },
                trailing = { SettingsSwitch(checked = state.screenshotsAllowed) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Devices) },
                title = stringResource(R.string.security_allowed_devices),
                onClick = { onActionClick(SecurityAction.ALLOWED_DEVICES) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.PhonelinkLock) },
                title = stringResource(R.string.security_remote_account),
                subtitle = stringResource(R.string.security_remote_account_desc),
                onClick = { onActionClick(SecurityAction.REMOTE_ACCOUNT_RESTRICTION) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.VerifiedUser) },
                title = stringResource(R.string.security_secure_transfers),
                onClick = { onActionClick(SecurityAction.SECURE_TRANSFERS) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.PersonOff) },
                title = stringResource(R.string.security_restrict_requests),
                onClick = { onActionClick(SecurityAction.RESTRICT_MONEY_REQUESTS) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Delete) },
                title = stringResource(R.string.security_delete_profile),
                onClick = { onActionClick(SecurityAction.DELETE_PROFILE) }
            )
        }
    }
}