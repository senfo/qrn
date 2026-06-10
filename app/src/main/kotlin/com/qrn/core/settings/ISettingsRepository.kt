package com.qrn.core.settings

import kotlinx.coroutines.flow.Flow

enum class RefreshInterval(val minutes: Int) {
    MIN_15(15), MIN_30(30), MIN_60(60), MANUAL(-1)
}

enum class AppTheme { SYSTEM, LIGHT, DARK }

enum class NotificationEvent { K_STORM, K_RECOVERY, SFI_JUMP, FLARE }

interface ISettingsRepository {
    fun observeRefreshInterval(): Flow<RefreshInterval>
    fun observeTheme(): Flow<AppTheme>
    fun observeNotificationEnabled(event: NotificationEvent): Flow<Boolean>

    suspend fun setRefreshInterval(interval: RefreshInterval)
    suspend fun setTheme(theme: AppTheme)
    suspend fun setNotificationEnabled(event: NotificationEvent, enabled: Boolean)

    suspend fun getLastNotificationTime(event: NotificationEvent): Long
    suspend fun setLastNotificationTime(event: NotificationEvent, epochMs: Long)

    suspend fun isNotificationPermissionPrompted(): Boolean
    suspend fun markNotificationPermissionPrompted()
}
