package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.usecase.GetSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashDestination {
    data object Login : SplashDestination
    data class PinLogin(val phone: String) : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getSession: GetSessionUseCase
) : ViewModel() {
    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()
    init {
        viewModelScope.launch {
            val session = runCatching { getSession() }.getOrNull()
            _destination.value =
                if (session != null) SplashDestination.PinLogin(session.phoneNumber)
                else SplashDestination.Login
        }
    }
}