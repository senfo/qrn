package com.qrn.dashboard.presentation.viewmodel

import app.cash.turbine.test
import com.qrn.core.connectivity.ConnectivityStatus
import com.qrn.core.connectivity.IConnectivityObserver
import com.qrn.dashboard.domain.model.DataSource
import com.qrn.dashboard.domain.model.SolarReading
import com.qrn.dashboard.domain.usecase.GetBandConditionsUseCase
import com.qrn.dashboard.domain.usecase.GetCurrentSolarDataUseCase
import com.qrn.dashboard.domain.usecase.RefreshSolarDataUseCase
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
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getSolarData      = mockk<GetCurrentSolarDataUseCase>()
    private val getBandConditions = mockk<GetBandConditionsUseCase>()
    private val refresh           = mockk<RefreshSolarDataUseCase>()
    private val connectivity      = mockk<IConnectivityObserver>()

    private fun reading(hoursOld: Long = 0L) = SolarReading(
        timestamp = Instant.now().minus(hoursOld, ChronoUnit.HOURS),
        sfi = 120, kIndex = 2, aIndex = 5, ssn = 80,
        xrayClass = null, source = DataSource.MERGED,
    )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { getSolarData() }      returns flowOf(null)
        every { getBandConditions() } returns flowOf(emptyList())
        every { connectivity.observe() } returns flowOf(ConnectivityStatus.AVAILABLE)
    }

    @AfterEach
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun buildVm() = DashboardViewModel(getSolarData, getBandConditions, refresh, connectivity)

    @Test
    fun `initial state has no reading and not loading`() = runTest {
        buildVm().uiState.test {
            val state = awaitItem()
            assertNull(state.solarReading)
            assertFalse(state.isLoading)
            cancel()
        }
    }

    @Test
    fun `reading emission reflects in uiState`() = runTest {
        val r = reading()
        every { getSolarData() } returns flowOf(r)
        buildVm().uiState.test {
            assertEquals(r, awaitItem().solarReading)
            cancel()
        }
    }

    @Test
    fun `isOffline true when connectivity unavailable`() = runTest {
        every { connectivity.observe() } returns flowOf(ConnectivityStatus.UNAVAILABLE)
        buildVm().uiState.test {
            assertTrue(awaitItem().isOffline)
            cancel()
        }
    }

    @Test
    fun `isStale true when reading is 24+ hours old`() = runTest {
        every { getSolarData() } returns flowOf(reading(hoursOld = 25))
        buildVm().uiState.test {
            assertTrue(awaitItem().isStale)
            cancel()
        }
    }

    @Test
    fun `refresh failure sets error message`() = runTest {
        coEvery { refresh() } returns Result.failure(RuntimeException("network error"))
        val vm = buildVm()
        vm.refresh()
        advanceUntilIdle()
        vm.uiState.test {
            assertNotNull(awaitItem().error)
            cancel()
        }
    }

    @Test
    fun `refresh success clears error`() = runTest {
        coEvery { refresh() } returns Result.success(Unit)
        val vm = buildVm()
        vm.refresh()
        advanceUntilIdle()
        vm.uiState.test {
            assertNull(awaitItem().error)
            cancel()
        }
    }
}
