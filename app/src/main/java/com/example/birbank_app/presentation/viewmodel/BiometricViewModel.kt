package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.usecase.SetBiometricEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface BiometricEvent {
    data object Finished : BiometricEvent
}

@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val setBiometricEnabled: SetBiometricEnabledUseCase
) : ViewModel() {

    private val _events = Channel<BiometricEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onActivated() {
        viewModelScope.launch {
            setBiometricEnabled(true)
            _events.send(BiometricEvent.Finished)
        }
    }

    fun onSkip() {
        _events.trySend(BiometricEvent.Finished)
    }
}