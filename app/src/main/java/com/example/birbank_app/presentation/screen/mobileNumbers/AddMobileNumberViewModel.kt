package com.example.birbank_app.presentation.screen.mobilenumbers

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.isLoading
import com.example.birbank_app.domain.model.DuplicateMobileNumberException
import com.example.birbank_app.domain.model.PhoneNumber
import com.example.birbank_app.domain.repository.HomeRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class AddMobileNumberUiState(
    val number: String = "",
    val name: String = "",
    val result: UiState<Unit> = UiState.Idle
) {
    val isLoading: Boolean get() = result.isLoading
    val canContinue: Boolean
        get() = PhoneNumber.isValid(number) && name.isNotBlank() && !isLoading
}

@HiltViewModel
class AddMobileNumberViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val homeRepository: HomeRepository
) : BaseViewModel<AddMobileNumberUiState>(AddMobileNumberUiState()) {
    private val phoneNumber: String = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
    fun onNumberChange(value: String) {
        updateState {
            it.copy(number = value.filter(Char::isDigit).take(PhoneNumber.NATIONAL_LENGTH))
        }
    }
    fun onNameChange(value: String) {
        updateState { it.copy(name = value.take(MAX_NAME_LENGTH)) }
    }
    fun onContinueClick() {
        val state = currentState
        if (!state.canContinue) return

        val number = PhoneNumber.toInternational(state.number)
        updateState { it.copy(result = UiState.Loading) }
        launchSafe(
            onError = { error ->
                updateState { s -> s.copy(result = UiState.Error(error.toMessageRes())) }
            }
        ) {
            homeRepository.addMobileNumber(phoneNumber, number, state.name.trim())
            updateState { it.copy(result = UiState.Success(Unit)) }
        }
    }
    fun onResultConsumed() {
        updateState { it.copy(result = UiState.Idle) }
    }
    private fun Throwable.toMessageRes(): Int = when (this) {
        is DuplicateMobileNumberException -> R.string.add_number_duplicate
        else -> R.string.generic_error
    }
    private companion object {
        const val MAX_NAME_LENGTH = 40
    }
}