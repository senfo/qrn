package com.qrn.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.qrn.core.settings.ISettingsRepository
import com.qrn.core.settings.NotificationEvent
import com.qrn.dashboard.domain.model.SolarReading
import com.qrn.dashboard.domain.model.XrayClass
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SolarNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: ISettingsRepository,
) {
    companion object {
        private const val CHANNEL_GEO  = "geomagnetic_storm"
        private const val CHANNEL_PROP = "propagation_update"
        private const val DEBOUNCE_MS  = 60 * 60 * 1000L  // 60 minutes
    }

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_GEO, "Geomagnetic Storms", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Alerts for geomagnetic storm onset and recovery" }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PROP, "Propagation Updates", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Alerts for significant propagation changes" }
        )
    }

    suspend fun evaluate(previous: SolarReading?, current: SolarReading) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        checkEvent(
            event     = NotificationEvent.K_STORM,
            channel   = CHANNEL_GEO,
            triggered = current.kIndex >= 4,
            unchanged = previous?.kIndex?.let { it >= 4 } ?: false,
            title     = "Geomagnetic Storm — K-index ${current.kIndex}",
            text      = "HF conditions on polar paths may be degraded.",
            id        = 1001,
        )

        checkEvent(
            event     = NotificationEvent.K_RECOVERY,
            channel   = CHANNEL_PROP,
            triggered = (previous?.kIndex ?: 0) >= 4 && current.kIndex <= 2,
            unchanged = false,
            title     = "Geomagnetic Conditions Settling — K-index ${current.kIndex}",
            text      = "HF propagation should be improving.",
            id        = 1002,
        )

        val sfiBefore = previous?.sfi ?: current.sfi
        checkEvent(
            event     = NotificationEvent.SFI_JUMP,
            channel   = CHANNEL_PROP,
            triggered = (current.sfi - sfiBefore) >= 15,
            unchanged = false,
            title     = "Solar Flux Jump — SFI ${current.sfi}",
            text      = "Improved propagation potential on higher bands.",
            id        = 1003,
        )

        checkEvent(
            event     = NotificationEvent.FLARE,
            channel   = CHANNEL_GEO,
            triggered = current.xrayClass in listOf(XrayClass.M, XrayClass.X),
            unchanged = previous?.xrayClass == current.xrayClass,
            title     = "Solar Flare — Class ${current.xrayClass?.name}",
            text      = "Possible HF radio blackout on sunlit side of Earth.",
            id        = 1004,
        )
    }

    private suspend fun checkEvent(
        event: NotificationEvent,
        channel: String,
        triggered: Boolean,
        unchanged: Boolean,
        title: String,
        text: String,
        id: Int,
    ) {
        if (!triggered) return
        if (!settings.observeNotificationEnabled(event).first()) return

        val now      = System.currentTimeMillis()
        val lastFire = settings.getLastNotificationTime(event)
        if (unchanged && (now - lastFire) < DEBOUNCE_MS) return

        NotificationCompat.Builder(context, channel)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(
                if (channel == CHANNEL_GEO) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .build()
            .also { NotificationManagerCompat.from(context).notify(id, it) }

        settings.setLastNotificationTime(event, now)
    }
}
