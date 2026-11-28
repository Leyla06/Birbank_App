package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.repository.BenefitsRepository
import com.example.birbank_app.presentation.utils.sampleBenefits
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveBenefitsUseCaseTest {

    private val repository = mockk<BenefitsRepository>()
    private val useCase = ObserveBenefitsUseCase(repository)

    @Test
    fun `returns benefits emitted by repository`() = runTest {
        val expected = sampleBenefits()
        every { repository.observeBenefits() } returns flowOf(expected)
        val result = useCase().first()
        assertEquals(expected, result)
        verify(exactly = 1) { repository.observeBenefits() }
    }
}