package com.qrn.history.presentation.viewmodel

import app.cash.turbine.test
import com.qrn.dashboard.domain.model.*
import com.qrn.dashboard.domain.usecase.GetBandConditionsForReadingUseCase
import com.qrn.history.domain.usecase.GetSolarHistoryUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getHistory         = mockk<GetSolarHistoryUseCase>()
    private val getBandConditions  = mockk<GetBandConditionsForReadingUseCase>()

    private fun reading(sfi: Int = 100) = SolarReading(
        timestamp = Instant.now(), sfi = sfi, kIndex = 2, aIndex = 5, ssn = 80,
        xrayClass = null, source = DataSource.MERGED,
    )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { getHistory() } returns flowOf(emptyList())
        every { getBandConditions(any(), any()) } returns emptyList()
    }

    @AfterEach
    fun teardown() { Dispatchers.resetMain() }

    private fun buildVm() = HistoryViewModel(getHistory, getBandConditions)

    @Test
    fun `isEmpty true when 0 readings`() = runTest {
        buildVm().uiState.test {
            assertTrue(awaitItem().isEmpty)
            cancel()
        }
    }

    @Test
    fun `isEmpty true when 1 reading`() = runTest {
        every { getHistory() } returns flowOf(listOf(reading()))
        buildVm().uiState.test {
            assertTrue(awaitItem().isEmpty)
            cancel()
        }
    }

    @Test
    fun `isEmpty false when 2 or more readings`() = runTest {
        every { getHistory() } returns flowOf(listOf(reading(), reading(sfi = 150)))
        buildVm().uiState.test {
            assertFalse(awaitItem().isEmpty)
            cancel()
        }
    }

    @Test
    fun `selectReading populates bandConditionsAtSelected`() = runTest {
        val r = reading()
        val fakeConditions = listOf(
            BandCondition(HfBand.M20, ConditionLevel.GOOD, listOf("test"), ConditionDelta.UNCHANGED)
        )
        every { getHistory() } returns flowOf(listOf(r, reading(sfi = 150)))
        every { getBandConditions(r, any()) } returns fakeConditions

        val vm = buildVm()
        vm.selectReading(r)
        advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(r, state.selectedReading)
            assertEquals(fakeConditions, state.bandConditionsAtSelected)
            cancel()
        }
    }
}
