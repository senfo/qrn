package com.qrn.dashboard.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qrn.dashboard.domain.model.BandCondition
import com.qrn.dashboard.domain.model.ConditionDelta
import com.qrn.dashboard.domain.model.ConditionLevel
import com.qrn.dashboard.domain.model.SolarIndexLevel

@Composable
fun BandConditionRow(condition: BandCondition, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text  = "${condition.band.meters}m",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(48.dp),
        )

        val levelColor = conditionLevelColor(condition.level)
        AssistChip(
            onClick = onClick,
            label   = { Text(condition.level.displayName) },
            colors  = AssistChipDefaults.assistChipColors(
                containerColor = levelColor.copy(alpha = 0.15f),
                labelColor     = levelColor,
            ),
        )

        Icon(
            imageVector        = when (condition.delta) {
                ConditionDelta.IMPROVED  -> Icons.Default.ArrowDropUp
                ConditionDelta.DEGRADED  -> Icons.Default.ArrowDropDown
                ConditionDelta.UNCHANGED -> Icons.Default.Remove
            },
            contentDescription = condition.delta.name,
            tint = when (condition.delta) {
                ConditionDelta.IMPROVED  -> MaterialTheme.colorScheme.primary
                ConditionDelta.DEGRADED  -> MaterialTheme.colorScheme.error
                ConditionDelta.UNCHANGED -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun conditionLevelColor(level: ConditionLevel) = when (level) {
    ConditionLevel.EXCELLENT -> MaterialTheme.colorScheme.primary
    ConditionLevel.GOOD      -> MaterialTheme.colorScheme.primary
    ConditionLevel.FAIR      -> MaterialTheme.colorScheme.tertiary
    ConditionLevel.POOR      -> MaterialTheme.colorScheme.error
}
