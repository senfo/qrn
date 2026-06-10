package com.qrn.core.notification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.qrn.core.settings.ISettingsRepository
import com.qrn.core.settings.NotificationEvent
import com.qrn.dashboard.domain.model.*
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class SolarNotificationManagerTest {

    private val context  = mockk<Context>(relaxed = true)
    private val settings = mockk<ISettingsRepository>(relaxed = true)

    // We mock the static NotificationManagerCompat factory
    private val notifManager = mockk<NotificationManagerCompat>(relaxed = true)

    private fun reading(
        sfi: Int = 120,
        kIndex: Int = 2,
        xrayClass: XrayClass? = null,
    ) = SolarReading(
        timestamp = Instant.now(),
        sfi = sfi, kIndex = kIndex, aIndex = 5, ssn = 80,
        xrayClass = xrayClass, source = DataSource.MERGED,
    )

    @BeforeEach
    fun setup() {
        mockkStatic(NotificationManagerCompat::class)
        every { NotificationManagerCompat.from(any()) } returns notifManager
        every { notifManager.areNotificationsEnabled() } returns true

        // Default: all events enabled, no previous fires
        every { settings.observeNotificationEnabled(any()) } returns flowOf(true)
        coEvery { settings.getLastNotificationTime(any()) } returns 0L
    }

    @Test
    fun `K_STORM fires when kIndex transitions to 4`() = runTest {
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(kIndex = 2), current = reading(kIndex = 4))
        verify { notifManager.notify(eq(1001), any()) }
    }

    @Test
    fun `K_STORM suppressed within 60 min with condition unchanged`() = runTest {
        val firedRecently = System.currentTimeMillis() - 1000L
        coEvery { settings.getLastNotificationTime(NotificationEvent.K_STORM) } returns firedRecently

        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(kIndex = 4), current = reading(kIndex = 5))
        verify(exactly = 0) { notifManager.notify(eq(1001), any()) }
    }

    @Test
    fun `K_RECOVERY fires after kIndex drops from 5 to 2`() = runTest {
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(kIndex = 5), current = reading(kIndex = 2))
        verify { notifManager.notify(eq(1002), any()) }
    }

    @Test
    fun `SFI_JUMP fires when delta is at least 15`() = runTest {
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(sfi = 100), current = reading(sfi = 115))
        verify { notifManager.notify(eq(1003), any()) }
    }

    @Test
    fun `SFI_JUMP does not fire for delta less than 15`() = runTest {
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(sfi = 100), current = reading(sfi = 114))
        verify(exactly = 0) { notifManager.notify(eq(1003), any()) }
    }

    @Test
    fun `FLARE fires for M-class flare`() = runTest {
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(), current = reading(xrayClass = XrayClass.M))
        verify { notifManager.notify(eq(1004), any()) }
    }

    @Test
    fun `FLARE fires for X-class flare`() = runTest {
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(), current = reading(xrayClass = XrayClass.X))
        verify { notifManager.notify(eq(1004), any()) }
    }

    @Test
    fun `notification disabled in settings suppresses posting`() = runTest {
        every { settings.observeNotificationEnabled(any()) } returns flowOf(false)
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(kIndex = 2), current = reading(kIndex = 5))
        verify(exactly = 0) { notifManager.notify(any(), any()) }
    }

    @Test
    fun `areNotificationsEnabled false suppresses all`() = runTest {
        every { notifManager.areNotificationsEnabled() } returns false
        val manager = SolarNotificationManager(context, settings)
        manager.evaluate(previous = reading(kIndex = 2), current = reading(kIndex = 5))
        verify(exactly = 0) { notifManager.notify(any(), any()) }
    }
}
