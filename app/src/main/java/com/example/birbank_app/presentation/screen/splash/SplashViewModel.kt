package com.example.birbank_app.presentation.screen.splash

import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.usecase.GetSessionUseCase
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

sealed interface SplashDestination {
    data object Login : SplashDestination
    data class PinLogin(val phone: String) : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    getSession: GetSessionUseCase
) : BaseViewModel<UiState<SplashDestination>>(UiState.Loading) {
    init {
        launchSafe(
            onError = { updateState { UiState.Success(SplashDestination.Login) } }
        ) {
            val session = getSession()
            updateState {
                UiState.Success(
                    if (session != null) SplashDestination.PinLogin(session.phoneNumber)
                    else SplashDestination.Login
                )
            }
        }
    }
}