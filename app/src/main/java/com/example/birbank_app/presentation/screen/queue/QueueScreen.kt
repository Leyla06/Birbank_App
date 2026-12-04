package com.example.birbank_app.presentation.screen.queue

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.model.QueueReservation
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun QueueRoute(
    onBackClick: () -> Unit,
    viewModel: QueueViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(state.confirmState) {
        when (val err = state.confirmState) {
            is UiState.Error -> {
                Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show()
            }
            else -> Unit
        }
    }
    BackHandler {
        viewModel.onBack(onBackClick)
    }
    QueueScreen(
        state = state,
        onBackClick = { viewModel.onBack(onBackClick) },
        onOpenReservationFlow = viewModel::onOpenReservationFlow,
        onOpenMyReservations = viewModel::onOpenMyReservations,
        onCustomerTypeSelected = viewModel::onCustomerTypeSelected,
        onServiceTypeSelected = viewModel::onServiceTypeSelected,
        onOpenPicker = viewModel::onOpenPicker,
        onDismissPicker = viewModel::onDismissPicker,
        onPickerValueSelected = viewModel::onPickerValueSelected,
        onConfirmReservation = viewModel::onConfirmReservation,
        onDoneAfterConfirmation = viewModel::onDoneAfterConfirmation,
        onViewMyReservationsFromSuccess = viewModel::onViewMyReservationsFromSuccess
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(
    state: QueueUiState,
    onBackClick: () -> Unit,
    onOpenReservationFlow: () -> Unit,
    onOpenMyReservations: () -> Unit,
    onCustomerTypeSelected: (CustomerType) -> Unit,
    onServiceTypeSelected: (String) -> Unit,
    onOpenPicker: (PickerType) -> Unit,
    onDismissPicker: () -> Unit,
    onPickerValueSelected: (String) -> Unit,
    onConfirmReservation: () -> Unit,
    onDoneAfterConfirmation: () -> Unit,
    onViewMyReservationsFromSuccess: () -> Unit
) {
    val colors = BirTheme.colors
    val context = LocalContext.current
    val title = when (state.step) {
        QueueStep.MENU -> stringResource(R.string.queue_title)
        QueueStep.CUSTOMER_TYPE -> stringResource(R.string.queue_reservation)
        QueueStep.SERVICE_TYPE -> state.customerType.label
        QueueStep.QUEUE_DETAILS -> stringResource(R.string.queue_reservation)
        QueueStep.CONFIRMATION -> stringResource(R.string.queue_success_title)
        QueueStep.MY_RESERVATIONS -> stringResource(R.string.my_reservations)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(
                    onClick = {
                        Toast.makeText(
                            context,
                            R.string.queue_info_toast,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            when (state.step) {
                QueueStep.MENU -> QueueMenuContent(
                    onReservationClick = onOpenReservationFlow,
                    onMyReservationsClick = onOpenMyReservations
                )
                QueueStep.CUSTOMER_TYPE -> CustomerTypeContent(
                    onSelect = onCustomerTypeSelected
                )
                QueueStep.SERVICE_TYPE -> {
                    val services = when (state.customerType) {
                        CustomerType.INDIVIDUALS -> QueueCatalog.individualServices
                        CustomerType.LEGAL_ENTITY -> QueueCatalog.legalEntityServices
                    }
                    ServiceTypeContent(
                        services = services,
                        onSelect = onServiceTypeSelected
                    )
                }
                QueueStep.QUEUE_DETAILS -> QueueDetailsContent(
                    state = state,
                    onOpenPicker = onOpenPicker,
                    onConfirm = onConfirmReservation
                )
                QueueStep.CONFIRMATION -> ReservationSuccessContent(
                    reservation = state.lastConfirmedReservation,
                    onViewMyReservations = onViewMyReservationsFromSuccess,
                    onDone = onDoneAfterConfirmation
                )
                QueueStep.MY_RESERVATIONS -> MyReservationsContent(
                    reservations = state.reservations,
                    onCreateReservation = onOpenReservationFlow
                )
            }
        }
        if (state.isConfirming) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.screenBackground.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.brand)
            }
        }
        val activePicker = state.activePicker
        if (activePicker != null) {
            val (options, currentValue) = when (activePicker) {
                PickerType.BRANCH -> QueueCatalog.branches to state.branchName
                PickerType.DATE -> state.availableDates to state.date
                PickerType.TIME -> state.availableTimes to state.time
            }
            ModalBottomSheet(
                onDismissRequest = onDismissPicker,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = colors.screenBackground
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    options.forEach { option ->
                        val isSelected = option == currentValue
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPickerValueSelected(option) }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colors.brand else colors.textPrimary
                            )
                        }
                        HorizontalDivider(color = colors.surface)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun QueueMenuContent(
    onReservationClick: () -> Unit,
    onMyReservationsClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        QueueActionTile(
            icon = Icons.Default.Add,
            title = stringResource(R.string.queue_reservation),
            onClick = onReservationClick
        )
        QueueActionTile(
            icon = Icons.Default.History,
            title = stringResource(R.string.my_reservations),
            onClick = onMyReservationsClick
        )
    }
}

@Composable
private fun CustomerTypeContent(
    onSelect: (CustomerType) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        QueueActionTile(
            icon = Icons.Default.Groups,
            title = CustomerType.INDIVIDUALS.label,
            onClick = { onSelect(CustomerType.INDIVIDUALS) }
        )
        QueueActionTile(
            icon = Icons.Default.BusinessCenter,
            title = CustomerType.LEGAL_ENTITY.label,
            onClick = { onSelect(CustomerType.LEGAL_ENTITY) }
        )
    }
}

@Composable
private fun ServiceTypeContent(
    services: List<String>,
    onSelect: (String) -> Unit
) {
    val colors = BirTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(services) { service ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(service) }
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = service,
                    fontSize = 16.sp,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textSecondary
                )
            }
            HorizontalDivider(
                color = colors.surface,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun QueueDetailsContent(
    state: QueueUiState,
    onOpenPicker: (PickerType) -> Unit,
    onConfirm: () -> Unit
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.queue_customer_label),
            fontSize = 13.sp,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = state.customerType.label,
            fontSize = 18.sp,
            color = colors.textPrimary
        )
        HorizontalDivider(color = colors.surface, modifier = Modifier.padding(vertical = 14.dp))

        Text(
            text = stringResource(R.string.queue_service_type_label),
            fontSize = 13.sp,
            color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = state.serviceType,
            fontSize = 18.sp,
            color = colors.textPrimary
        )
        HorizontalDivider(color = colors.surface, modifier = Modifier.padding(vertical = 14.dp))

        Text(
            text = stringResource(R.string.queue_details_section),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        QueueDetailSelectorRow(
            icon = Icons.Default.LocationOn,
            value = state.branchName,
            subtitle = stringResource(R.string.queue_change_branch),
            onClick = { onOpenPicker(PickerType.BRANCH) }
        )
        QueueDetailSelectorRow(
            icon = Icons.Default.CalendarToday,
            value = state.date,
            subtitle = stringResource(R.string.queue_change_date),
            onClick = { onOpenPicker(PickerType.DATE) }
        )
        QueueDetailSelectorRow(
            icon = Icons.Default.Schedule,
            value = state.time,
            subtitle = stringResource(R.string.queue_change_time),
            onClick = { onOpenPicker(PickerType.TIME) }
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onConfirm,
            enabled = !state.isConfirming,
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
                text = stringResource(R.string.queue_confirm),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ReservationSuccessContent(
    reservation: QueueReservation?,
    onViewMyReservations: () -> Unit,
    onDone: () -> Unit
) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = colors.brand,
            modifier = Modifier.size(68.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = reservation?.ticketNumber.orEmpty(),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.queue_success_subtitle),
            fontSize = 14.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryLine(stringResource(R.string.queue_customer_label), reservation?.customerType?.label.orEmpty())
                SummaryLine(stringResource(R.string.queue_service_type_label), reservation?.serviceType.orEmpty())
                SummaryLine(stringResource(R.string.queue_branch_label), reservation?.branchName.orEmpty())
                SummaryLine(stringResource(R.string.queue_date_label), reservation?.date.orEmpty())
                SummaryLine(stringResource(R.string.queue_time_label), reservation?.time.orEmpty())
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onViewMyReservations,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brand,
                contentColor = colors.onBrand
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = stringResource(R.string.my_reservations),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .height(50.dp)
        ) {
            Text(
                text = stringResource(R.string.transfer_success_done),
                fontSize = 15.sp,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun MyReservationsContent(
    reservations: List<QueueReservation>,
    onCreateReservation: () -> Unit
) {
    val colors = BirTheme.colors
    if (reservations.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = stringResource(R.string.queue_no_reservations),
                fontSize = 16.sp,
                color = colors.textSecondary,
                modifier = Modifier.align(Alignment.Center)
            )
            Button(
                onClick = onCreateReservation,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brand,
                    contentColor = colors.onBrand
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .height(54.dp)
            ) {
                Text(
                    text = stringResource(R.string.queue_online_reservation_btn),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reservations, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.serviceType,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = item.ticketNumber,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.brand
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${item.branchName} • ${item.customerType.label}",
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${item.date}  ${item.time}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueActionTile(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 17.sp,
            color = colors.textPrimary
        )
    }
    HorizontalDivider(
        color = colors.surface,
        modifier = Modifier.padding(start = 74.dp, end = 16.dp)
    )
}

@Composable
private fun QueueDetailSelectorRow(
    icon: ImageVector,
    value: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.brand,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                fontSize = 16.sp,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = colors.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = colors.textSecondary
        )
    }
    HorizontalDivider(
        color = colors.surface,
        modifier = Modifier.padding(start = 58.dp)
    )
}

@Composable
private fun SummaryLine(label: String, value: String) {
    val colors = BirTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = colors.textSecondary)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}