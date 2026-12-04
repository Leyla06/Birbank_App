package com.example.birbank_app.presentation.screen.profile

import androidx.lifecycle.SavedStateHandle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.UserProfile
import com.example.birbank_app.domain.repository.SessionRepository
import com.example.birbank_app.domain.repository.UserRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import com.example.birbank_app.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class ProfileUiState(
    val profile: UiState<UserProfile> = UiState.Loading,
    val showSignOutDialog: Boolean = false,
    val isSigningOut: Boolean = false,
    val isSignedOut: Boolean = false,
    val action: UiState<Unit> = UiState.Idle
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    userRepository: UserRepository,
    private val sessionRepository: SessionRepository
) : BaseViewModel<ProfileUiState>(ProfileUiState()) {

    init {
        val phone = savedStateHandle.get<String>(Routes.ARG_PHONE).orEmpty()
        userRepository.observeProfile(phone)
            .collectUiState(R.string.profile_load_error) { copy(profile = it) }
    }
    fun onSignOutClick() {
        updateState { it.copy(showSignOutDialog = true) }
    }
    fun onSignOutDismiss() {
        updateState { it.copy(showSignOutDialog = false) }
    }
    fun onSignOutConfirm() {
        if (currentState.isSigningOut) return
        updateState { it.copy(showSignOutDialog = false, isSigningOut = true) }
        launchSafe(
            onError = {
                updateState {
                    it.copy(
                        isSigningOut = false,
                        action = UiState.Error(R.string.sign_out_error)
                    )
                }
            }
        ) {
            sessionRepository.signOut()
            updateState { it.copy(isSignedOut = true) }
        }
    }
    fun onActionConsumed() {
        updateState { it.copy(action = UiState.Idle) }
    }
}