package com.qrn.dashboard.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.qrn.dashboard.domain.model.SolarIndexLevel
import com.qrn.dashboard.domain.model.SolarReading

@Composable
fun SolarIndexCard(reading: SolarReading) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Solar Conditions", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                IndexCell(
                    label  = "SFI",
                    value  = reading.sfi.toString(),
                    level  = SolarIndexLevel.forSfi(reading.sfi),
                    badge  = if (reading.sfi >= 150) "Excellent" else null,
                )
                IndexCell(
                    label  = "K-index",
                    value  = reading.kIndex.toString(),
                    level  = SolarIndexLevel.forKIndex(reading.kIndex),
                    badge  = if (reading.kIndex >= 5) "Storm" else null,
                )
                IndexCell(
                    label  = "A-index",
                    value  = reading.aIndex.toString(),
                    level  = SolarIndexLevel.forAIndex(reading.aIndex),
                )
                IndexCell(
                    label  = "SSN",
                    value  = reading.ssn.toString(),
                    level  = SolarIndexLevel.forSsn(reading.ssn),
                )
            }
        }
    }
}

@Composable
private fun IndexCell(
    label: String,
    value: String,
    level: SolarIndexLevel,
    badge: String? = null,
) {
    val color = levelColor(level)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.heightIn(min = 48.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
        badge?.let {
            SuggestionChip(
                onClick = {},
                label   = { Text(it, style = MaterialTheme.typography.labelSmall) },
                colors  = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = color.copy(alpha = 0.15f),
                ),
            )
        }
    }
}

@Composable
internal fun levelColor(level: SolarIndexLevel): Color = when (level) {
    SolarIndexLevel.GOOD -> MaterialTheme.colorScheme.primary
    SolarIndexLevel.FAIR -> MaterialTheme.colorScheme.tertiary
    SolarIndexLevel.POOR -> MaterialTheme.colorScheme.error
}
