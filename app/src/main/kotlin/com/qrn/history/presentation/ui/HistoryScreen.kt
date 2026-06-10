package com.qrn.history.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrn.history.presentation.viewmodel.HistoryViewModel

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Solar History", style = MaterialTheme.typography.headlineSmall)

        if (state.isEmpty) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text  = "Not enough data yet.\nPull to refresh on the Dashboard to collect readings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            SolarHistoryChart(
                readings          = state.readings,
                onReadingSelected = viewModel::selectReading,
                modifier          = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            )

            state.selectedReading?.let { reading ->
                HistoryDetailCard(
                    reading        = reading,
                    bandConditions = state.bandConditionsAtSelected ?: emptyList(),
                )
            }
        }
    }
}
