package com.breakdex.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.*
import com.breakdex.ui.component.SectionHeader

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = BreakSpacing.screen.dp,
                end = BreakSpacing.screen.dp,
                top = BreakSpacing.xxl.dp,
                bottom = BreakSpacing.xxl.dp
            )
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(Modifier.height(BreakSpacing.xs.dp))
        Text(
            "Configure your training experience",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Spacer(Modifier.height(BreakSpacing.xl.dp))

        SectionHeader("Learning")

        SettingsRow(
            icon = Icons.Rounded.Settings,
            title = "FSRS Scheduler",
            subtitle = "Desired retention: 85%. Learning steps: 10min."
        )

        SettingsRow(
            icon = Icons.Rounded.Palette,
            title = "Appearance",
            subtitle = "System theme, accent colors"
        )

        Spacer(Modifier.height(BreakSpacing.md.dp))
        SectionHeader("Data")

        SettingsRow(
            icon = Icons.Rounded.CloudSync,
            title = "Cloud Sync",
            subtitle = "Configure iCloud, Google Drive, or S3"
        )

        SettingsRow(
            icon = Icons.Rounded.Storage,
            title = "Storage",
            subtitle = "Manage video files and free space"
        )

        Spacer(Modifier.height(BreakSpacing.md.dp))
        SectionHeader("About")

        SettingsRow(
            icon = Icons.Rounded.Info,
            title = "Breakdex",
            subtitle = "Version 1.0.0 — KMP Edition"
        )
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(BreakRadius.md),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.padding(vertical = BreakSpacing.xxs.dp)
    ) {
        Row(
            modifier = Modifier.padding(BreakSpacing.md.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(BreakSpacing.md.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
