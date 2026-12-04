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
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayArrow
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
fun AppSettingsRoute(
    onBackClick: () -> Unit = {},
    onActionClick: (AppSettingsAction) -> Unit = {},
    viewModel: AppSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    AppSettingsScreen(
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
        onSheetDismiss = viewModel::onSheetDismiss
    )
}

@Composable
fun AppSettingsScreen(
    state: AppSettingsUiState,
    versionName: String,
    onBackClick: () -> Unit = {},
    onActionClick: (AppSettingsAction) -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onAppearanceClick: () -> Unit = {},
    onLanguagePicked: (AppLanguage) -> Unit = {},
    onThemePicked: (AppTheme) -> Unit = {},
    onLanguageConfirm: () -> Unit = {},
    onThemeConfirm: () -> Unit = {},
    onSheetDismiss: () -> Unit = {}
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SettingsHeader(title = stringResource(R.string.settings_application), onBackClick = onBackClick)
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
                leading = {
                    Text(
                        text = "G Pay",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                },
                title = stringResource(R.string.settings_google_pay),
                onClick = { onActionClick(AppSettingsAction.GOOGLE_PAY) }
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Palette) },
                title = stringResource(R.string.settings_appearance),
                subtitle = stringResource(state.theme.labelRes()),
                onClick = onAppearanceClick
            )
            SettingsRow(
                leading = { SettingsIcon(Icons.Outlined.Description) },
                title = stringResource(R.string.settings_terms),
                onClick = { onActionClick(AppSettingsAction.TERMS) }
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