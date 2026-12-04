package com.example.birbank_app.presentation.screen.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun ProfileRoute(
    onBackClick: () -> Unit = {},
    onActionClick: (ProfileAction) -> Unit = {},
    onSignedOut: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.isSignedOut) {
        if (state.isSignedOut) onSignedOut()
    }
    LaunchedEffect(state.action) {
        val action = state.action
        if (action is UiState.Error) {
            Toast.makeText(context, action.message, Toast.LENGTH_SHORT).show()
            viewModel.onActionConsumed()
        }
    }

    ProfileScreen(
        state = state,
        onBackClick = onBackClick,
        onActionClick = onActionClick,
        onSignOutClick = viewModel::onSignOutClick,
        onSignOutConfirm = viewModel::onSignOutConfirm,
        onSignOutDismiss = viewModel::onSignOutDismiss
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBackClick: () -> Unit = {},
    onActionClick: (ProfileAction) -> Unit = {},
    onSignOutClick: () -> Unit = {},
    onSignOutConfirm: () -> Unit = {},
    onSignOutDismiss: () -> Unit = {}
) {
    val colors = BirTheme.colors
    val listState = rememberLazyListState()
    val scrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val context = LocalContext.current
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ProfileTopBar(scrolled = scrolled, onBackClick = onBackClick)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp)
        ) {
            item(key = "header") {
                ProfileHeaderCard(
                    profile = state.profile,
                    onClick = { onActionClick(ProfileAction.BIR_ID) }
                )
            }
            item(key = "orders") {
                Spacer(Modifier.height(20.dp))
                ProfileSectionTitle(R.string.profile_orders)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileOrderCard(
                        icon = Icons.Default.Luggage,
                        title = R.string.profile_my_trips,
                        subtitle = R.string.profile_my_trips_desc,
                        onClick = { onActionClick(ProfileAction.TRIPS) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    ProfileOrderCard(
                        icon = Icons.Default.Description,
                        title = R.string.profile_documents_delivery,
                        subtitle = R.string.profile_documents_delivery_desc,
                        onClick = { onActionClick(ProfileAction.DOCUMENTS_DELIVERY) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
            item(key = "contracts") {
                Spacer(Modifier.height(16.dp))
                ProfileSectionTitle(R.string.profile_contracts_section)
                Spacer(Modifier.height(2.dp))
                ProfileMenuRow(
                    icon = Icons.Default.Draw,
                    title = R.string.profile_my_contracts,
                    subtitle = R.string.profile_my_contracts_desc,
                    onClick = { onActionClick(ProfileAction.CONTRACTS) }
                )
            }
            item(key = "permissions") {
                Spacer(Modifier.height(16.dp))
                ProfileSectionTitle(R.string.profile_permissions_section)
                Spacer(Modifier.height(2.dp))
                ProfileMenuRow(
                    icon = Icons.Default.Gavel,
                    title = R.string.profile_my_delegations,
                    subtitle = R.string.profile_my_delegations_desc,
                    onClick = { onActionClick(ProfileAction.DELEGATIONS) }
                )
                ProfileMenuRow(
                    icon = Icons.Default.AccountBalance,
                    title = R.string.profile_open_banking,
                    subtitle = R.string.profile_open_banking_desc,
                    onClick = { onActionClick(ProfileAction.OPEN_BANKING) }
                )
            }
            item(key = "settings") {
                Spacer(Modifier.height(16.dp))
                ProfileSectionTitle(R.string.profile_settings_section)
                Spacer(Modifier.height(2.dp))
                ProfileMenuRow(
                    icon = Icons.Default.PhoneAndroid,
                    title = R.string.profile_app_settings,
                    onClick = { onActionClick(ProfileAction.APP_SETTINGS) }
                )
                ProfileMenuRow(
                    icon = Icons.Default.Shield,
                    title = R.string.profile_security,
                    onClick = { onActionClick(ProfileAction.SECURITY) }
                )
            }
            item(key = "sign_out") {
                Spacer(Modifier.height(20.dp))
                SignOutButton(
                    enabled = !state.isSigningOut,
                    onClick = onSignOutClick
                )
                Text(
                    text = stringResource(R.string.profile_app_version, versionName),
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }
        }
    }
    if (state.showSignOutDialog) {
        SignOutDialog(onDismiss = onSignOutDismiss, onConfirm = onSignOutConfirm)
    }
}