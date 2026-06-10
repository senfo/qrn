package com.qrn.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ISettingsRepository {

    private object Keys {
        val REFRESH_INTERVAL     = intPreferencesKey("refresh_interval_minutes")
        val THEME                = stringPreferencesKey("theme")
        val NOTIF_K_STORM        = booleanPreferencesKey("notif_k_storm")
        val NOTIF_K_RECOVERY     = booleanPreferencesKey("notif_k_recovery")
        val NOTIF_SFI_JUMP       = booleanPreferencesKey("notif_sfi_jump")
        val NOTIF_FLARE          = booleanPreferencesKey("notif_flare")
        val NOTIF_PERMISSION     = booleanPreferencesKey("notif_permission_prompted")
        fun lastNotif(event: NotificationEvent) =
            longPreferencesKey("last_notif_${event.name.lowercase()}")
    }

    override fun observeRefreshInterval(): Flow<RefreshInterval> =
        dataStore.data.map { prefs ->
            val minutes = prefs[Keys.REFRESH_INTERVAL] ?: RefreshInterval.MIN_30.minutes
            RefreshInterval.entries.firstOrNull { it.minutes == minutes } ?: RefreshInterval.MIN_30
        }

    override fun observeTheme(): Flow<AppTheme> =
        dataStore.data.map { prefs ->
            prefs[Keys.THEME]?.let { AppTheme.valueOf(it) } ?: AppTheme.SYSTEM
        }

    override fun observeNotificationEnabled(event: NotificationEvent): Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[notifKey(event)] ?: true
        }

    override suspend fun setRefreshInterval(interval: RefreshInterval) {
        dataStore.edit { it[Keys.REFRESH_INTERVAL] = interval.minutes }
    }

    override suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { it[Keys.THEME] = theme.name }
    }

    override suspend fun setNotificationEnabled(event: NotificationEvent, enabled: Boolean) {
        dataStore.edit { it[notifKey(event)] = enabled }
    }

    override suspend fun getLastNotificationTime(event: NotificationEvent): Long =
        dataStore.data.first()[Keys.lastNotif(event)] ?: 0L

    override suspend fun setLastNotificationTime(event: NotificationEvent, epochMs: Long) {
        dataStore.edit { it[Keys.lastNotif(event)] = epochMs }
    }

    override suspend fun isNotificationPermissionPrompted(): Boolean =
        dataStore.data.first()[Keys.NOTIF_PERMISSION] ?: false

    override suspend fun markNotificationPermissionPrompted() {
        dataStore.edit { it[Keys.NOTIF_PERMISSION] = true }
    }

    private fun notifKey(event: NotificationEvent): Preferences.Key<Boolean> = when (event) {
        NotificationEvent.K_STORM    -> Keys.NOTIF_K_STORM
        NotificationEvent.K_RECOVERY -> Keys.NOTIF_K_RECOVERY
        NotificationEvent.SFI_JUMP   -> Keys.NOTIF_SFI_JUMP
        NotificationEvent.FLARE      -> Keys.NOTIF_FLARE
    }
}
