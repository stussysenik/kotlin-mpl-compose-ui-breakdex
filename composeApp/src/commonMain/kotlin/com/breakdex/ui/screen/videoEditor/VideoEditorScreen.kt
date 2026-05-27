package com.breakdex.ui.screen.videoEditor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.*
import com.breakdex.ui.component.*

@Composable
fun VideoEditorScreen(
    videoPath: String,
    onBack: () -> Unit = {},
    onSaved: (String) -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    var trimStart by remember { mutableStateOf(0f) }
    var trimEnd by remember { mutableStateOf(1f) }
    var speed by remember { mutableStateOf(1f) }
    var rotation by remember { mutableStateOf(0f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = BreakSpacing.screen.dp,
            end = BreakSpacing.screen.dp,
            top = BreakSpacing.lg.dp,
            bottom = BreakSpacing.xxl.dp
        ),
        verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.Close, "Cancel") }
                    Text(
                        "Edit Video",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                TextButton(onClick = { onSaved(videoPath) }) { Text("Done") }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Videocam,
                        null,
                        modifier = Modifier.size(64.dp),
                        tint = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(BreakSpacing.lg.dp),
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
                ) {
                    Text("Trim", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Start", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = trimStart,
                                onValueChange = { if (it < trimEnd) trimStart = it },
                                valueRange = 0f..1f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("End", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = trimEnd,
                                onValueChange = { if (it > trimStart) trimEnd = it },
                                valueRange = 0f..1f
                            )
                        }
                    }

                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.2f))

                    Text("Speed", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp)
                    ) {
                        listOf(0.5f to "0.5x", 0.75f to "0.75x", 1f to "1x", 1.5f to "1.5x", 2f to "2x").forEach { (s, label) ->
                            FilterChip(
                                selected = speed == s,
                                onClick = { speed = s },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.2f))

                    Text("Rotation", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(0f to "0°", 90f to "90°", 180f to "180°", 270f to "270°").forEach { (r, label) ->
                            FilterChip(
                                selected = rotation == r,
                                onClick = { rotation = r },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(BreakSpacing.md.dp))
            PrimaryButton(
                label = "Save",
                onClick = { onSaved(videoPath) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
