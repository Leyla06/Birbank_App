package com.example.birbank_app.presentation.viewmodel

import android.util.Log
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.core.dataOrNull
import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.usecase.ObserveBenefitsUseCase
import com.example.birbank_app.presentation.screen.benefits.BenefitsViewModel
import com.example.birbank_app.presentation.utils.MainDispatcherRule
import com.example.birbank_app.presentation.utils.sampleBenefits
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class BenefitsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observeBenefits = mockk<ObserveBenefitsUseCase>()

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `initial state is loading until the flow emits`() {
        every { observeBenefits() } returns MutableSharedFlow<Benefits>()
        val viewModel = BenefitsViewModel(observeBenefits)
        assertEquals(UiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `loads benefits on init and exposes them as success`() = runTest {
        val expected = sampleBenefits()
        every { observeBenefits() } returns flowOf(expected)
        val viewModel = BenefitsViewModel(observeBenefits)
        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        assertEquals(expected, state.dataOrNull)
        verify(exactly = 1) { observeBenefits() }
    }

    @Test
    fun `shows error state when the flow fails`() = runTest {
        every { observeBenefits() } returns flow<Benefits> { throw IllegalStateException("boom") }
        val viewModel = BenefitsViewModel(observeBenefits)
        val state = viewModel.uiState.value
        assertEquals(UiState.Error(R.string.benefits_load_error), state)
        assertNull(state.dataOrNull)
    }

    @Test
    fun `updates state when the flow emits a new value`() = runTest {
        val source = MutableSharedFlow<Benefits>()
        every { observeBenefits() } returns source
        val first = sampleBenefits()
        val second = first.copy(banner = null)
        val viewModel = BenefitsViewModel(observeBenefits)
        source.emit(first)
        assertEquals(first, viewModel.uiState.value.dataOrNull)
        source.emit(second)
        assertEquals(second, viewModel.uiState.value.dataOrNull)
    }

    @Test
    fun `retry reloads data after an error`() = runTest {
        every { observeBenefits() } returnsMany listOf(
            flow<Benefits> { throw IllegalStateException("boom") },
            flowOf(sampleBenefits())
        )

        val viewModel = BenefitsViewModel(observeBenefits)
        assertTrue(viewModel.uiState.value is UiState.Error)
        viewModel.onRetry()
        assertTrue(viewModel.uiState.value is UiState.Success)
        assertNotNull(viewModel.uiState.value.dataOrNull)
        verify(exactly = 2) { observeBenefits() }
    }

    @Test
    fun `retry cancels the previous collection`() = runTest {
        val first = MutableSharedFlow<Benefits>()
        val second = MutableSharedFlow<Benefits>()
        every { observeBenefits() } returnsMany listOf(first, second)
        val viewModel = BenefitsViewModel(observeBenefits)
        assertEquals(1, first.subscriptionCount.value)
        viewModel.onRetry()
        assertEquals(0, first.subscriptionCount.value)
        assertEquals(1, second.subscriptionCount.value)
    }
}