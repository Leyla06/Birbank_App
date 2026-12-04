package com.example.birbank_app.presentation.screen.queue

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.usecase.CreateQueueReservationUseCase
import com.example.birbank_app.domain.usecase.ObserveQueueReservationsUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class QueueViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeQueueReservationsUseCase: ObserveQueueReservationsUseCase,
    private val createQueueReservationUseCase: CreateQueueReservationUseCase
) : BaseViewModel<QueueUiState>(QueueUiState()) {
    private val phone: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    init {
        refreshSchedule()
        observeQueueReservationsUseCase(phone).collectSafely(
            onError = { }
        ) { list ->
            updateState { it.copy(reservations = list) }
        }
    }
    private fun refreshSchedule() {
        val dates = QueueCatalog.availableDates()
        val firstDate = dates.firstOrNull().orEmpty()
        val times = QueueCatalog.availableTimes(firstDate)
        val firstTime = times.firstOrNull().orEmpty()

        updateState {
            it.copy(
                availableDates = dates,
                availableTimes = times,
                date = firstDate,
                time = firstTime
            )
        }
    }
    fun onOpenReservationFlow() {
        refreshSchedule()
        updateState { it.copy(step = QueueStep.CUSTOMER_TYPE, confirmState = UiState.Idle) }
    }
    fun onOpenMyReservations() {
        updateState { it.copy(step = QueueStep.MY_RESERVATIONS) }
    }
    fun onCustomerTypeSelected(type: CustomerType) {
        val defaultService = when (type) {
            CustomerType.INDIVIDUALS -> QueueCatalog.individualServices.first()
            CustomerType.LEGAL_ENTITY -> QueueCatalog.legalEntityServices.first()
        }
        updateState {
            it.copy(
                customerType = type,
                serviceType = defaultService,
                step = QueueStep.SERVICE_TYPE
            )
        }
    }
    fun onServiceTypeSelected(service: String) {
        updateState {
            it.copy(
                serviceType = service,
                step = QueueStep.QUEUE_DETAILS
            )
        }
    }
    fun onOpenPicker(picker: PickerType) {
        updateState { it.copy(activePicker = picker) }
    }
    fun onDismissPicker() {
        updateState { it.copy(activePicker = null) }
    }
    fun onPickerValueSelected(value: String) {
        updateState { state ->
            when (state.activePicker) {
                PickerType.BRANCH -> state.copy(branchName = value, activePicker = null)
                PickerType.DATE -> {
                    val updatedTimes = QueueCatalog.availableTimes(value)
                    val updatedTime = if (state.time in updatedTimes) {
                        state.time
                    } else {
                        updatedTimes.firstOrNull().orEmpty()
                    }
                    state.copy(
                        date = value,
                        availableTimes = updatedTimes,
                        time = updatedTime,
                        activePicker = null
                    )
                }
                PickerType.TIME -> state.copy(time = value, activePicker = null)
                null -> state
            }
        }
    }
    fun onConfirmReservation() {
        val state = currentState
        if (state.isConfirming) return

        execute(
            errorMessage = R.string.generic_error,
            reduce = { copy(confirmState = it) }
        ) {
            val created = createQueueReservationUseCase(
                phone = phone,
                customerType = state.customerType,
                serviceType = state.serviceType,
                branchName = state.branchName,
                date = state.date,
                time = state.time
            ).getOrThrow()

            updateState {
                it.copy(
                    lastConfirmedReservation = created,
                    step = QueueStep.CONFIRMATION
                )
            }
            created
        }
    }
    fun onDoneAfterConfirmation() {
        updateState {
            it.copy(
                step = QueueStep.MENU,
                confirmState = UiState.Idle
            )
        }
    }
    fun onViewMyReservationsFromSuccess() {
        updateState {
            it.copy(
                step = QueueStep.MY_RESERVATIONS,
                confirmState = UiState.Idle
            )
        }
    }
    fun onBack(onExitScreen: () -> Unit) {
        val state = currentState
        if (state.activePicker != null) {
            updateState { it.copy(activePicker = null) }
            return
        }
        when (state.step) {
            QueueStep.MENU -> onExitScreen()
            QueueStep.CUSTOMER_TYPE,
            QueueStep.MY_RESERVATIONS -> updateState { it.copy(step = QueueStep.MENU) }
            QueueStep.SERVICE_TYPE -> updateState { it.copy(step = QueueStep.CUSTOMER_TYPE) }
            QueueStep.QUEUE_DETAILS -> updateState { it.copy(step = QueueStep.SERVICE_TYPE) }
            QueueStep.CONFIRMATION -> updateState { it.copy(step = QueueStep.MENU) }
        }
    }
}