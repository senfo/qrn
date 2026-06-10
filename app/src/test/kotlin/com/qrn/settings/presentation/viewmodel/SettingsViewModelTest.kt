package com.qrn.settings.presentation.viewmodel

import app.cash.turbine.test
import com.qrn.core.settings.*
import com.qrn.core.worker.WorkManagerScheduler
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val settings   = mockk<ISettingsRepository>(relaxed = true)
    private val scheduler  = mockk<WorkManagerScheduler>(relaxed = true)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { settings.observeRefreshInterval() }          returns flowOf(RefreshInterval.MIN_30)
        every { settings.observeTheme() }                    returns flowOf(AppTheme.SYSTEM)
        every { settings.observeNotificationEnabled(any()) } returns flowOf(true)
    }

    @AfterEach
    fun teardown() { Dispatchers.resetMain() }

    private fun buildVm() = SettingsViewModel(settings, scheduler)

    @Test
    fun `initial state loaded from repository`() = runTest {
        buildVm().uiState.test {
            val state = awaitItem()
            assertEquals(RefreshInterval.MIN_30, state.refreshInterval)
            assertEquals(AppTheme.SYSTEM, state.theme)
            assertTrue(state.notificationsEnabled.values.all { it })
            cancel()
        }
    }

    @Test
    fun `setRefreshInterval persists and schedules`() = runTest {
        val vm = buildVm()
        vm.setRefreshInterval(RefreshInterval.MANUAL)
        advanceUntilIdle()
        coVerify { settings.setRefreshInterval(RefreshInterval.MANUAL) }
        verify { scheduler.schedule(RefreshInterval.MANUAL) }
    }

    @Test
    fun `setRefreshInterval MANUAL cancels work via scheduler`() = runTest {
        val vm = buildVm()
        vm.setRefreshInterval(RefreshInterval.MANUAL)
        advanceUntilIdle()
        verify { scheduler.schedule(RefreshInterval.MANUAL) }
    }

    @Test
    fun `setTheme persists correctly`() = runTest {
        val vm = buildVm()
        vm.setTheme(AppTheme.DARK)
        advanceUntilIdle()
        coVerify { settings.setTheme(AppTheme.DARK) }
    }

    @Test
    fun `setNotificationEnabled persists correctly`() = runTest {
        val vm = buildVm()
        vm.setNotificationEnabled(NotificationEvent.FLARE, false)
        advanceUntilIdle()
        coVerify { settings.setNotificationEnabled(NotificationEvent.FLARE, false) }
    }
}
