package com.qrn.settings.presentation.viewmodel

import com.qrn.core.settings.AppTheme
import com.qrn.core.settings.NotificationEvent
import com.qrn.core.settings.RefreshInterval

data class SettingsUiState(
    val refreshInterval: RefreshInterval = RefreshInterval.MIN_30,
    val notificationsEnabled: Map<NotificationEvent, Boolean> = NotificationEvent.entries
        .associateWith { true },
    val theme: AppTheme = AppTheme.SYSTEM,
)
