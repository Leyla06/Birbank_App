package com.example.birbank_app.presentation.screen.auth.pin

import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.usecase.SavePinUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

const val PIN_LENGTH = 4

data class CreatePinUiState(
    val enteredCount: Int = 0,
    val isConfirmStep: Boolean = false,
    val result: UiState<Unit> = UiState.Idle
)

@HiltViewModel
class CreatePinViewModel @Inject constructor(
    private val savePin: SavePinUseCase
) : BaseViewModel<CreatePinUiState>(CreatePinUiState()) {
    private var pin = ""
    private var firstPin = ""
    fun onNumberClick(number: String) {
        if (pin.length >= PIN_LENGTH || currentState.result.isLoading) return
        pin += number
        if (pin.length < PIN_LENGTH) {
            publish()
            return
        }
        when {
            !currentState.isConfirmStep -> {
                firstPin = pin
                pin = ""
                publish(isConfirmStep = true)
            }
            pin == firstPin -> {
                publish()
                save(pin)
            }
            else -> {
                pin = ""
                firstPin = ""
                publish(isConfirmStep = false)
            }
        }
    }

    fun onBackspaceClick() {
        if (pin.isEmpty()) return
        pin = pin.dropLast(1)
        publish()
    }

    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }

    private fun save(confirmedPin: String) {
        updateState { it.copy(result = UiState.Loading) }
        launchSafe(
            onError = {
                pin = ""
                firstPin = ""
                updateState { s ->
                    s.copy(
                        enteredCount = 0,
                        isConfirmStep = false,
                        result = UiState.Error(R.string.generic_error)
                    )
                }
            }
        ) {
            savePin(confirmedPin)
            updateState { it.copy(result = UiState.Success(Unit)) }
        }
    }
    private fun publish(isConfirmStep: Boolean = currentState.isConfirmStep) {
        updateState { it.copy(enteredCount = pin.length, isConfirmStep = isConfirmStep) }
    }
}