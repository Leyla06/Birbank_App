package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.usecase.SavePinUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

const val PIN_LENGTH = 4

data class CreatePinUiState(
    val enteredCount: Int = 0,
    val isConfirmStep: Boolean = false
)
sealed interface CreatePinEvent {
    data object PinCreated : CreatePinEvent
}
@HiltViewModel
class CreatePinViewModel @Inject constructor(
    private val savePin: SavePinUseCase
) : ViewModel() {
    private var pin = ""
    private var firstPin = ""
    private val _uiState = MutableStateFlow(CreatePinUiState())
    val uiState: StateFlow<CreatePinUiState> = _uiState.asStateFlow()
    private val _events = Channel<CreatePinEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    fun onNumberClick(number: String) {
        if (pin.length >= PIN_LENGTH) return
        pin += number

        if (pin.length == PIN_LENGTH) {
            if (!_uiState.value.isConfirmStep) {
                firstPin = pin
                pin = ""
                publish(isConfirmStep = true)
                return
            }
            if (pin == firstPin) {
                val confirmedPin = pin
                viewModelScope.launch {
                    savePin(confirmedPin)
                    _events.send(CreatePinEvent.PinCreated)
                }
            } else {
                pin = ""
                firstPin = ""
                publish(isConfirmStep = false)
                return
            }
        }
        publish()
    }
    fun onBackspaceClick() {
        if (pin.isNotEmpty()) {
            pin = pin.dropLast(1)
            publish()
        }
    }
    private fun publish(isConfirmStep: Boolean = _uiState.value.isConfirmStep) {
        _uiState.value = CreatePinUiState(
            enteredCount = pin.length,
            isConfirmStep = isConfirmStep
        )
    }
}