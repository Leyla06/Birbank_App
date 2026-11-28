package com.example.birbank_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.usecase.ObserveBenefitsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BenefitsUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val benefits: Benefits? = null
)

@HiltViewModel
class BenefitsViewModel @Inject constructor(
    private val observeBenefits: ObserveBenefitsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(BenefitsUiState())
    val uiState: StateFlow<BenefitsUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null
    init {
        load()
    }
    fun onRetry() {
        _uiState.update { it.copy(isLoading = true, hasError = false) }
        load()
    }
    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            observeBenefits()
                .catch { _uiState.update { it.copy(isLoading = false, hasError = true) } }
                .collect { benefits ->
                    _uiState.update {
                        it.copy(isLoading = false, hasError = false, benefits = benefits)
                    }
                }
        }
    }
}