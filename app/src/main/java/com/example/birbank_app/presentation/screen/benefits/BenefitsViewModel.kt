package com.example.birbank_app.presentation.screen.benefits

import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.repository.BenefitsRepository
import com.example.birbank_app.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class BenefitsViewModel @Inject constructor(
    private val benefitsRepository: BenefitsRepository
) : BaseViewModel<UiState<Benefits>>(UiState.Loading) {
    private var loadJob: Job? = null
    init {
        load()
    }
    fun onRetry() = load()
    private fun load() {
        loadJob?.cancel()
        loadJob = benefitsRepository.observeBenefits()
            .collectUiState(R.string.benefits_load_error) { it }
    }
}