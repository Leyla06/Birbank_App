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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Screenshot
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.AppLanguage
import com.example.birbank_app.domain.model.AppTheme
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun MoreSettingsRoute(
    onBackClick: () -> Unit = {},
    onActionClick: (MoreSettingsAction) -> Unit = {},
    viewModel: MoreSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    MoreSettingsScreen(
        state = state,
        versionName = versionName,
        onBackClick = onBackClick,
        onActionClick = onActionClick,
        onLanguageClick = viewModel::onLanguageClick,
        onAppearanceClick = viewModel::onAppearanceClick,
        onLanguagePicked = viewModel::onLanguagePicked,
        onThemePicked = viewModel::onThemePicked,
        onLanguageConfirm = viewModel::onLanguageConfirm,
        onThemeConfirm = viewModel::onThemeConfirm,
        onSheetDismiss = viewModel::onSheetDismiss,
        onBiometricChange = viewModel::onBiometricChange,
        onScreenshotsChange = viewModel::onScreenshotsChange
    )
}

@Composable
fun MoreSettingsScreen(
    state: MoreSettingsUiState,
    versionName: String,
    onBackClick: () -> Unit = {},
    onActionClick: (MoreSettingsAction) -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onAppearanceClick: () -> Unit = {},
    onLanguagePicked: (AppLanguage) -> Unit = {},
    onThemePicked: (AppTheme) -> Unit = {},
    onLanguageConfirm: () -> Unit = {},
    onThemeConfirm: () -> Unit = {},
    onSheetDismiss: () -> Unit = {},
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
        SettingsHeader(
            title = stringResource(R.string.more_svc_settings),
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Language) },
                title = stringResource(R.string.settings_language),
                subtitle = state.language.nativeName(),
                onClick = onLanguageClick
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.VerifiedUser) },
                title = stringResource(R.string.security_secure_transfers),
                onClick = { onActionClick(MoreSettingsAction.SECURE_TRANSFERS) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.PersonOff) },
                title = stringResource(R.string.security_restrict_requests),
                onClick = { onActionClick(MoreSettingsAction.RESTRICT_MONEY_REQUESTS) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Palette) },
                title = stringResource(R.string.settings_appearance),
                subtitle = stringResource(state.theme.labelRes()),
                onClick = onAppearanceClick
            )
            SettingsSectionLabel(text = stringResource(R.string.security_title))
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Key) },
                title = stringResource(R.string.security_change_passcode),
                onClick = { onActionClick(MoreSettingsAction.CHANGE_PASSCODE) }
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
                onClick = { onActionClick(MoreSettingsAction.ALLOWED_DEVICES) }
            )
            SettingsSectionLabel(text = stringResource(R.string.settings_about_application))
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Description) },
                title = stringResource(R.string.settings_terms),
                onClick = { onActionClick(MoreSettingsAction.TERMS) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.PlayArrow) },
                title = stringResource(R.string.settings_version),
                subtitle = versionName,
                onClick = null,
                trailing = {}
            )
        }
    }
    when (state.sheet) {
        SettingsSheet.LANGUAGE -> ChoiceBottomSheet(
            title = stringResource(R.string.settings_choose_language),
            options = AppLanguage.entries,
            selected = state.pendingLanguage,
            label = { it.nativeName() },
            onSelect = onLanguagePicked,
            onConfirm = onLanguageConfirm,
            onDismiss = onSheetDismiss
        )
        SettingsSheet.APPEARANCE -> ChoiceBottomSheet(
            title = stringResource(R.string.settings_choose_appearance),
            options = AppTheme.entries,
            selected = state.pendingTheme,
            label = { stringResource(it.labelRes()) },
            onSelect = onThemePicked,
            onConfirm = onThemeConfirm,
            onDismiss = onSheetDismiss
        )
        null -> Unit
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = BirTheme.colors.textSecondary,
        modifier = Modifier.padding(top = 18.dp, bottom = 6.dp)
    )
}