package com.example.birbank_app.presentation.screen.more

import androidx.lifecycle.ViewModel
import com.example.birbank_app.presentation.screen.more.BankProductType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class MoreUiState(
    val selectedTab: BankProductType = BankProductType.LOANS
)

@HiltViewModel
class MoreViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(MoreUiState())
    val uiState: StateFlow<MoreUiState> = _uiState.asStateFlow()

    fun onTabSelected(tab: BankProductType) {
        _uiState.update { it.copy(selectedTab = tab) }
    }
}