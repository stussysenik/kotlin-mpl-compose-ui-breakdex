@file:OptIn(ExperimentalMaterial3Api::class)
package com.breakdex.ui.screen.add

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.Move
import com.breakdex.ui.component.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject

@Composable
fun AddScreen(
    onNavigateToCreateCombo: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var moveCount by remember { mutableStateOf(4) }
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val categories by repository.getAllCategories().collectAsState(initial = emptyList())
    var showCategoryDropdown by remember { mutableStateOf(false) }

    fun reset() {
        name = ""
        category = ""
        notes = ""
        moveCount = 4
        saved = false
        error = null
    }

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
            "Add Move",
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(Modifier.height(BreakSpacing.xs.dp))
        Text(
            "Catalog a new move to your arsenal",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Spacer(Modifier.height(BreakSpacing.xl.dp))

        // Name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Move Name") },
            placeholder = { Text("e.g. Windmill, Flare, Headspin") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            shape = RoundedCornerShape(BreakRadius.sm.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BreakColors.accent,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )

        Spacer(Modifier.height(BreakSpacing.md.dp))

        // Category
        ExposedDropdownMenuBox(
            expanded = showCategoryDropdown,
            onExpandedChange = { showCategoryDropdown = it }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category") },
                placeholder = { Text("e.g. Power, Freeze, Footwork") },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown) },
                shape = RoundedCornerShape(BreakRadius.sm.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BreakColors.accent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            )
            if (categories.isNotEmpty()) {
                ExposedDropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(BreakSpacing.md.dp))

        // Count
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Count",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.width(100.dp)
            )
            repeat(8) { i ->
                val count = i + 1
                IconButton(
                    onClick = { moveCount = count },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        if (count <= moveCount) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        null,
                        tint = if (count <= moveCount) BreakColors.accent
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(BreakSpacing.md.dp))

        // Notes
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            placeholder = { Text("Tips, variations, source...") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            maxLines = 5,
            shape = RoundedCornerShape(BreakRadius.sm.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BreakColors.accent,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )

        Spacer(Modifier.height(BreakSpacing.xl.dp))

        // Error
        error?.let { msg ->
            Text(
                msg,
                style = MaterialTheme.typography.bodySmall.copy(color = BreakColors.error),
                modifier = Modifier.padding(bottom = BreakSpacing.sm.dp)
            )
        }

        // Save button
        PrimaryButton(
            label = if (saved) "Saved" else "Save Move",
            onClick = {
                if (name.isBlank()) {
                    error = "Name is required"
                    return@PrimaryButton
                }
                saving = true
                error = null
                scope.launch {
                    try {
                        repository.insertMove(
                            Move(
                                id = uuid4().toString(),
                                name = name.trim(),
                                category = category.ifBlank { "default" },
                                notes = notes.ifBlank { null },
                                moveCount = moveCount,
                                createdAt = Clock.System.now()
                            )
                        )
                        saved = true
                        reset()
                    } catch (e: Exception) {
                        error = e.message ?: "Failed to save"
                    } finally {
                        saving = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !saving && name.isNotBlank()
        )

        Spacer(Modifier.height(BreakSpacing.md.dp))

        // Video placeholder note
        Surface(
            shape = RoundedCornerShape(BreakRadius.sm.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.padding(BreakSpacing.md.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Videocam,
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(BreakSpacing.sm.dp))
                Text(
                    "Video recording will be available via platform APIs.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
            }
        }

        Spacer(Modifier.height(BreakSpacing.xl.dp))

        // Create Combo
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToCreateCombo() },
            shape = RoundedCornerShape(BreakRadius.md.dp),
            color = BreakColors.accent.copy(alpha = 0.06f)
        ) {
            Row(
                modifier = Modifier.padding(BreakSpacing.lg.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Layers,
                    null,
                    tint = BreakColors.accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(BreakSpacing.md.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Create Combo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = BreakColors.accent
                        )
                    )
                    Text(
                        "Combine moves into a sequence",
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
}
