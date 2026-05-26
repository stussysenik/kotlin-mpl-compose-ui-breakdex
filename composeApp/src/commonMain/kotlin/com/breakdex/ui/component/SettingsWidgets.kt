package com.breakdex.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakRadius
import com.breakdex.design.BreakSpacing

@Composable
fun ColorSettingTile(
    label: String,
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showPicker = true }
            .padding(horizontal = BreakSpacing.md.dp, vertical = BreakSpacing.sm.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(currentColor)
            )
            Spacer(Modifier.width(BreakSpacing.sm.dp))
            Icon(
                imageVector = Icons.Default.ColorLens,
                contentDescription = "Pick color",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showPicker) {
        val presetColors = listOf(
            Color(0xFF1F5EFF), Color(0xFFE53935), Color(0xFF43A047),
            Color(0xFFFB8C00), Color(0xFF8E24AA), Color(0xFF00ACC1),
            Color(0xFFD81B60), Color(0xFF5E35B1), Color(0xFF3949AB),
            Color(0xFF00897B), Color(0xFF7CB342), Color(0xFFFDD835)
        )

        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Choose $label") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                    ) {
                        presetColors.take(6).forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        onColorSelected(color)
                                        showPicker = false
                                    }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                    ) {
                        presetColors.drop(6).forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        onColorSelected(color)
                                        showPicker = false
                                    }
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SettingsGearButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
