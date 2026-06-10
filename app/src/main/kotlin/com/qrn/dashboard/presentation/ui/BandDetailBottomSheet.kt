package com.qrn.dashboard.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qrn.dashboard.domain.model.BandCondition

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandDetailBottomSheet(condition: BandCondition, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text  = "${condition.band.meters}m — ${condition.level.displayName}",
                style = MaterialTheme.typography.titleMedium,
            )
            HorizontalDivider()
            Text("Why this rating:", style = MaterialTheme.typography.labelMedium)
            condition.reasoning.forEach { reason ->
                Text(
                    text  = "• $reason",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
