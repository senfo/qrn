package com.qrn.settings.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qrn.core.settings.AppTheme
import com.qrn.core.settings.ISettingsRepository
import com.qrn.core.settings.NotificationEvent
import com.qrn.core.settings.RefreshInterval
import com.qrn.core.worker.WorkManagerScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: ISettingsRepository,
    private val scheduler: WorkManagerScheduler,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settings.observeRefreshInterval(),
        settings.observeTheme(),
        combine(
            NotificationEvent.entries.map { settings.observeNotificationEnabled(it) }
        ) { bools ->
            NotificationEvent.entries.zip(bools.toList()).toMap()
        },
    ) { interval, theme, notifs ->
        SettingsUiState(
            refreshInterval      = interval,
            notificationsEnabled = notifs,
            theme                = theme,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setRefreshInterval(interval: RefreshInterval) {
        viewModelScope.launch {
            settings.setRefreshInterval(interval)
            scheduler.schedule(interval)
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    fun setNotificationEnabled(event: NotificationEvent, enabled: Boolean) {
        viewModelScope.launch { settings.setNotificationEnabled(event, enabled) }
    }
}
