package com.qrn.settings.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrn.core.settings.AppTheme
import com.qrn.core.settings.NotificationEvent
import com.qrn.core.settings.RefreshInterval
import com.qrn.settings.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        // Refresh Interval
        SettingsSection(title = "Background Refresh") {
            RefreshInterval.entries.forEach { interval ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = state.refreshInterval == interval,
                        onClick  = { viewModel.setRefreshInterval(interval) },
                    )
                    val label = when (interval) {
                        RefreshInterval.MIN_15 -> "Every 15 minutes"
                        RefreshInterval.MIN_30 -> "Every 30 minutes"
                        RefreshInterval.MIN_60 -> "Every hour"
                        RefreshInterval.MANUAL -> "Manual only"
                    }
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Notifications
        SettingsSection(title = "Notifications") {
            NotificationEvent.entries.forEach { event ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val label = when (event) {
                        NotificationEvent.K_STORM    -> "Geomagnetic storm onset"
                        NotificationEvent.K_RECOVERY -> "Geomagnetic recovery"
                        NotificationEvent.SFI_JUMP   -> "Solar flux increase (+15)"
                        NotificationEvent.FLARE      -> "M/X class solar flare"
                    }
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked         = state.notificationsEnabled[event] ?: true,
                        onCheckedChange = { viewModel.setNotificationEnabled(event, it) },
                    )
                }
            }
        }

        // Theme
        SettingsSection(title = "Theme") {
            AppTheme.entries.forEach { theme ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = state.theme == theme,
                        onClick  = { viewModel.setTheme(theme) },
                    )
                    Text(
                        text  = theme.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        HorizontalDivider()
        content()
    }
}
