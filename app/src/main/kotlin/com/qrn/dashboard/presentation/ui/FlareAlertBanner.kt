package com.qrn.dashboard.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qrn.dashboard.domain.model.XrayClass

@Composable
fun FlareAlertBanner(xrayClass: XrayClass, onDismiss: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = "Solar Flare — Class ${xrayClass.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    text  = "Possible HF blackout on sunlit side of Earth.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            IconButton(
                onClick  = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector         = Icons.Default.Close,
                    contentDescription  = "Dismiss",
                    tint                = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}
