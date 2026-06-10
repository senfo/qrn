package com.qrn.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.qrn.core.database.SolarReadingDao
import com.qrn.core.notification.SolarNotificationManager
import com.qrn.dashboard.data.repository.toDomain
import com.qrn.dashboard.domain.usecase.RefreshSolarDataUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class SolarDataSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val refresh: RefreshSolarDataUseCase,
    private val notificationManager: SolarNotificationManager,
    private val dao: SolarReadingDao,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val refreshResult = refresh()
        if (refreshResult.isFailure) {
            return if (runAttemptCount < 3) Result.retry() else Result.failure()
        }

        val current  = dao.observeLatest().first()?.toDomain()
        val previous = dao.getSecondLatest()?.toDomain()
        if (current != null) {
            notificationManager.evaluate(previous, current)
        }

        return Result.success()
    }
}
