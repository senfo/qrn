package com.qrn.dashboard.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrn.dashboard.presentation.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh    = viewModel::refresh,
        modifier     = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                if (state.isOffline) {
                    FilterChip(
                        selected = true,
                        onClick  = {},
                        label    = { Text("Offline — showing cached data") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (state.isStale) {
                    Text(
                        text  = "Data may be outdated (>24 hours old)",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            state.solarReading?.xrayClass?.let { xray ->
                item {
                    FlareAlertBanner(
                        xrayClass = xray,
                        onDismiss = { /* dismiss handled by viewModel if needed */ },
                    )
                }
            }

            state.solarReading?.let { reading ->
                item { SolarIndexCard(reading = reading) }
            }

            items(state.bandConditions) { condition ->
                BandConditionRow(
                    condition = condition,
                    onClick   = { viewModel.selectBand(condition.band) },
                )
            }

            state.error?.let { error ->
                item {
                    Text(
                        text  = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }

    state.selectedBand?.let { band ->
        val condition = state.bandConditions.firstOrNull { it.band == band }
        condition?.let {
            BandDetailBottomSheet(
                condition = it,
                onDismiss = { viewModel.selectBand(null) },
            )
        }
    }
}
