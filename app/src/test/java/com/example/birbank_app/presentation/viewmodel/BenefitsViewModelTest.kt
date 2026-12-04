package com.example.birbank_app.presentation.viewmodel

import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.usecase.ObserveBenefitsUseCase
import com.example.birbank_app.presentation.screen.benefits.BenefitsViewModel
import com.example.birbank_app.presentation.utils.MainDispatcherRule
import com.example.birbank_app.presentation.utils.sampleBenefits
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BenefitsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observeBenefits = mockk<ObserveBenefitsUseCase>()

    @Test
    fun `loads benefits and stops loading`() = runTest {
        val expected = sampleBenefits()
        every { observeBenefits() } returns flowOf(expected)

        val viewModel = BenefitsViewModel(observeBenefits)
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        assertEquals(expected, state.benefits)
    }

    @Test
    fun `shows error when the flow fails`() = runTest {
        every { observeBenefits() } returns flow<Benefits> { throw IllegalStateException("boom") }

        val viewModel = BenefitsViewModel(observeBenefits)
        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertTrue(state.hasError)
        assertNull(state.benefits)
    }

    @Test
    fun `retry reloads data after an error`() = runTest {
        every { observeBenefits() } returnsMany listOf(
            flow<Benefits> { throw IllegalStateException("boom") },
            flowOf(sampleBenefits())
        )

        val viewModel = BenefitsViewModel(observeBenefits)
        assertTrue(viewModel.uiState.value.hasError)

        viewModel.onRetry()

        assertFalse(viewModel.uiState.value.hasError)
        assertNotNull(viewModel.uiState.value.benefits)
    }
}