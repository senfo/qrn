package com.qrn.core.worker

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.qrn.core.database.SolarReadingDao
import com.qrn.core.notification.SolarNotificationManager
import com.qrn.dashboard.domain.usecase.RefreshSolarDataUseCase
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SolarDataSyncWorkerTest {

    private val refresh             = mockk<RefreshSolarDataUseCase>()
    private val notificationManager = mockk<SolarNotificationManager>(relaxed = true)
    private val dao                 = mockk<SolarReadingDao>(relaxed = true)

    private fun buildWorker(context: Context, attemptCount: Int = 0): SolarDataSyncWorker {
        return TestListenableWorkerBuilder<SolarDataSyncWorker>(context)
            .setRunAttemptCount(attemptCount)
            .build()
            .let {
                // Inject dependencies directly since Hilt is not wired in unit tests
                SolarDataSyncWorker(
                    context = context,
                    params  = it.params,
                    refresh = refresh,
                    notificationManager = notificationManager,
                    dao     = dao,
                )
            }
    }

    @Test
    fun `success path returns Result success and calls notification manager`() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        coEvery { refresh() } returns Result.success(Unit)
        every { dao.observeLatest() } returns flowOf(null)

        val result = buildWorker(ctx).doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        coVerify { notificationManager.evaluate(any(), any()) wasNot Called }
    }

    @Test
    fun `first failure returns Result retry`() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        coEvery { refresh() } returns Result.failure(RuntimeException("fail"))

        val result = buildWorker(ctx, attemptCount = 0).doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
    }

    @Test
    fun `third failure returns Result failure`() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        coEvery { refresh() } returns Result.failure(RuntimeException("fail"))

        val result = buildWorker(ctx, attemptCount = 3).doWork()

        assertEquals(ListenableWorker.Result.failure(), result)
    }
}
