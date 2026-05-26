package com.breakdex.ui.screen.settings

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.*
import com.breakdex.ui.component.SectionHeader

@Composable
fun SettingsScreen(
    onNavigateToSection: (String) -> Unit = {},
    onNavigateToAuth: () -> Unit = {}
) {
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
            icon = Icons.Rounded.Visibility,
            title = "Viewing Mode",
            subtitle = "Card display and viewing preferences",
            onClick = { onNavigateToSection("Viewing Mode") }
        )

        SettingsRow(
            icon = Icons.Rounded.TextFields,
            title = "Font",
            subtitle = "Typography and text size",
            onClick = { onNavigateToSection("Font") }
        )

        SettingsRow(
            icon = Icons.Rounded.Palette,
            title = "Accent Color",
            subtitle = "Customize your accent color",
            onClick = { onNavigateToSection("Accent Color") }
        )

        SettingsRow(
            icon = Icons.Rounded.Label,
            title = "Labels",
            subtitle = "Manage move and combo labels",
            onClick = { onNavigateToSection("Labels") }
        )

        Spacer(Modifier.height(BreakSpacing.md.dp))
        SectionHeader("Data")

        SettingsRow(
            icon = Icons.Rounded.Category,
            title = "Categories",
            subtitle = "Manage move categories",
            onClick = { onNavigateToSection("Categories") }
        )

        SettingsRow(
            icon = Icons.Rounded.FileUpload,
            title = "Export",
            subtitle = "Export your data",
            onClick = { onNavigateToSection("Export") }
        )

        SettingsRow(
            icon = Icons.Rounded.FileDownload,
            title = "Import",
            subtitle = "Import data from backup",
            onClick = { onNavigateToSection("Import") }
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
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .padding(vertical = BreakSpacing.xxs.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(BreakRadius.md.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp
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
