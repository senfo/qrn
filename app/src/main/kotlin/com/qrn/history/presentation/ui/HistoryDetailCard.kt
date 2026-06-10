package com.qrn.history.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qrn.dashboard.domain.model.BandCondition
import com.qrn.dashboard.domain.model.SolarReading
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HistoryDetailCard(reading: SolarReading, bandConditions: List<BandCondition>) {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
        .withZone(ZoneId.of("UTC"))

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text  = formatter.format(reading.timestamp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                LabeledValue("SFI", reading.sfi.toString())
                LabeledValue("K", reading.kIndex.toString())
                LabeledValue("A", reading.aIndex.toString())
                LabeledValue("SSN", reading.ssn.toString())
            }

            if (bandConditions.isNotEmpty()) {
                HorizontalDivider()
                Text("Band conditions at this time:", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bandConditions) { condition ->
                        SuggestionChip(
                            onClick = {},
                            label   = { Text("${condition.band.meters}m: ${condition.level.displayName}") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
