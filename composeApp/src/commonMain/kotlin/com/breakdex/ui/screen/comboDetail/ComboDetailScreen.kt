package com.breakdex.ui.screen.comboDetail

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.ComboMove
import com.breakdex.domain.model.LearningState
import com.breakdex.ui.component.*
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboDetailScreen(
    comboId: String,
    onBack: () -> Unit = {},
    onEdit: (String) -> Unit = {},
    onDeleted: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val combo by repository.getComboById(comboId).collectAsState(initial = null)
    val moves by repository.getComboMoves(comboId).collectAsState(initial = emptyList())

    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete combo?", fontWeight = FontWeight.Bold) },
            text = { Text("This will remove \"${combo?.name}\" and all its steps.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            deleting = true
                            repository.deleteCombo(comboId)
                            deleting = false
                            showDeleteDialog = false
                            onDeleted()
                        }
                    },
                    enabled = !deleting
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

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
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, "Back")
                }
                Row {
                    IconButton(onClick = { combo?.let { onEdit(it.id) } }) {
                        Icon(Icons.Rounded.Edit, "Edit", tint = colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Rounded.Delete, "Delete", tint = colorScheme.error)
                    }
                }
            }
        }

        combo?.let { c ->
            item {
                Column {
                    Text(
                        c.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                    if (!c.notes.isNullOrBlank()) {
                        Spacer(Modifier.height(BreakSpacing.xs.dp))
                        Text(
                            c.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Steps (${moves.size})"
            )
        }

        if (moves.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Rounded.List, null, modifier = Modifier.size(48.dp), tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f)) },
                    title = "No steps yet",
                    subtitle = "Add moves to build this combo"
                )
            }
        } else {
            itemsIndexed(moves) { index, move ->
                ComboStepCard(
                    stepIndex = index + 1,
                    move = move,
                    isLast = index == moves.lastIndex
                )
            }
        }

        item {
            Spacer(Modifier.height(BreakSpacing.md.dp))
        }
    }
}

@Composable
private fun ComboStepCard(
    stepIndex: Int,
    move: ComboMove,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakRadius.md.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BreakSpacing.md.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(BreakRadius.sm.dp),
                color = colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "$stepIndex",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(Modifier.width(BreakSpacing.sm.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    move.moveName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatePill(state = LearningState.fromString(move.moveState))
                    if (move.moveCategory != "default") {
                        Text(
                            move.moveCategory,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
