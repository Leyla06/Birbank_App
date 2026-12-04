package com.example.birbank_app.presentation.screen.mobile

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.MobileLastPayment
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.domain.model.PhoneNumber.normalizePhone

@Composable
fun MobilePaymentRoute(
    onBackClick: () -> Unit,
    onProceedToPayment: (targetPhone: String) -> Unit,
    viewModel: MobilePaymentViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasContactsPermission = granted }
    LaunchedEffect(hasContactsPermission) {
        if (!hasContactsPermission) {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }
    val selectNumberAndPay: (String, String) -> Unit = { phone, label ->
        viewModel.onPhoneChosenForPayment(targetPhone = phone, title = label)
        onProceedToPayment(phone)
    }
    BackHandler(enabled = state.step == MobileStep.MANUAL_INPUT) {
        viewModel.onBackToSelection()
    }
    MobilePaymentScreen(
        state = state,
        onBackClick = {
            if (state.step == MobileStep.MANUAL_INPUT) viewModel.onBackToSelection()
            else onBackClick()
        },
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onMyNumberTopUpClick = { selectNumberAndPay(state.myNumber, "") },
        onEnterManuallyClick = viewModel::onOpenManualInput,
        onLastPaymentClick = { item -> selectNumberAndPay(item.phone, item.title) },
        onContactClick = { contact ->
            selectNumberAndPay(normalizePhone(contact.phone), contact.name)
        },
        onManualDigitsChange = viewModel::onManualDigitsChange,
        onManualContinueClick = {
            if (state.isManualNumberValid) {
                selectNumberAndPay(state.fullManualPhone, "")
            }
        }
    )
}

@Composable
fun MobilePaymentScreen(
    state: MobilePaymentUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMyNumberTopUpClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onLastPaymentClick: (MobileLastPayment) -> Unit,
    onContactClick: (Contact) -> Unit,
    onManualDigitsChange: (String) -> Unit,
    onManualContinueClick: () -> Unit
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = stringResource(R.string.mobile_screen_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        if (state.catalogState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.brand)
            }
            return@Column
        }
        when (state.step) {
            MobileStep.SELECTION -> MobileSelectionContent(
                state = state,
                onSearchQueryChange = onSearchQueryChange,
                onMyNumberTopUpClick = onMyNumberTopUpClick,
                onEnterManuallyClick = onEnterManuallyClick,
                onLastPaymentClick = onLastPaymentClick,
                onContactClick = onContactClick
            )
            MobileStep.MANUAL_INPUT -> ManualNumberContent(
                digits = state.manualDigits,
                isValid = state.isManualNumberValid,
                onDigitsChange = onManualDigitsChange,
                onContinueClick = onManualContinueClick
            )
        }
    }
}
@Composable
private fun MobileSelectionContent(
    state: MobilePaymentUiState,
    onSearchQueryChange: (String) -> Unit,
    onMyNumberTopUpClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onLastPaymentClick: (MobileLastPayment) -> Unit,
    onContactClick: (Contact) -> Unit
) {
    val colors = BirTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 15.sp, color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.brand),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (state.searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.home_search),
                                    fontSize = 15.sp,
                                    color = colors.textSecondary
                                )
                            }
                            inner()
                        }
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.brand),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SimCard,
                                contentDescription = null,
                                tint = colors.onBrand,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.mobile_my_number),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = state.myNumber,
                                fontSize = 14.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.screenBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onMyNumberTopUpClick)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.mobile_top_up),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.brand
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onEnterManuallyClick)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.screenBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = colors.brand,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.mobile_enter_manually),
                        fontSize = 16.sp,
                        color = colors.textPrimary
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
        }
        if (state.filteredLastPayments.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.mobile_last_payments),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(state.filteredLastPayments, key = { it.id }) { payment ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLastPaymentClick(payment) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QuestionMark,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        if (payment.title.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = payment.title,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = payment.phone,
                            fontSize = 14.sp,
                            color = colors.textSecondary
                        )
                    }
                }
                HorizontalDivider(
                    color = colors.surface,
                    modifier = Modifier.padding(start = 74.dp, end = 16.dp)
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
        item {
            Text(
                text = stringResource(R.string.mobile_choose_contacts),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        state.groupedContacts.forEach { group ->
            item(key = "header_${group.header}") {
                Text(
                    text = group.header,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            items(group.contacts, key = { "${group.header}_${it.phone}_${it.name}" }) { contact ->
                val initials = contact.name.trim()
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                    .ifEmpty { "+" }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onContactClick(contact) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = contact.name.ifBlank { contact.phone },
                            fontSize = 16.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = contact.phone,
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    }
                }
                HorizontalDivider(
                    color = colors.surface,
                    modifier = Modifier.padding(start = 74.dp, end = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun ManualNumberContent(
    digits: String,
    isValid: Boolean,
    onDigitsChange: (String) -> Unit,
    onContinueClick: () -> Unit
) {
    val colors = BirTheme.colors
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = digits,
            onValueChange = onDigitsChange,
            singleLine = true,
            label = {
                Text(
                    text = stringResource(R.string.phone_num_title),
                    color = colors.textSecondary
                )
            },
            prefix = {
                Text(
                    text = "+994 ",
                    fontSize = 16.sp,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { if (isValid) onContinueClick() }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                cursorColor = colors.brand,
                focusedBorderColor = colors.outline.copy(alpha = 0.35f),
                unfocusedBorderColor = colors.outline.copy(alpha = 0.25f),
                focusedContainerColor = colors.screenBackground,
                unfocusedContainerColor = colors.screenBackground
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
        )
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onContinueClick,
            enabled = isValid,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .height(54.dp)
        ) {
            Text(
                text = stringResource(R.string.transfer_continue),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}