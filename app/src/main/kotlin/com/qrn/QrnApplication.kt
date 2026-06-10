package com.qrn

import android.app.Application
import com.qrn.core.notification.SolarNotificationManager
import com.qrn.core.settings.ISettingsRepository
import com.qrn.core.worker.WorkManagerScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class QrnApplication : Application() {

    @Inject lateinit var notificationManager: SolarNotificationManager
    @Inject lateinit var settings: ISettingsRepository
    @Inject lateinit var scheduler: WorkManagerScheduler

    override fun onCreate() {
        super.onCreate()
        notificationManager.createChannels()

        CoroutineScope(Dispatchers.IO).launch {
            val interval = settings.observeRefreshInterval().first()
            scheduler.schedule(interval)
        }
    }
}
