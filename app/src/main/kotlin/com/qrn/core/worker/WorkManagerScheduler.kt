package com.qrn.core.worker

import android.content.Context
import androidx.work.*
import com.qrn.core.settings.RefreshInterval
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class WorkManagerScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun schedule(interval: RefreshInterval) {
        val wm = WorkManager.getInstance(context)
        if (interval == RefreshInterval.MANUAL) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }

        val request = PeriodicWorkRequestBuilder<SolarDataSyncWorker>(
            interval.minutes.toLong(), TimeUnit.MINUTES,
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()

        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    companion object {
        const val WORK_NAME = "solar_data_sync"
    }
}
