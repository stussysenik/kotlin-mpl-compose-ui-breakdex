package com.breakdex.ui.screen.lab

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabDetailScreen(
    labId: String,
    onBack: () -> Unit = {},
    onMoveClick: (String) -> Unit = {},
    onDeleted: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val lab by repository.labs.getById(labId).collectAsState(initial = null)
    val entries by repository.labs.getEntries(labId).collectAsState(initial = emptyList())
    val milestones by repository.labs.getMilestones(labId).collectAsState(initial = emptyList())
    var showDeleteDialog by remember { mutableStateOf(false) }
    var newEntryContent by remember { mutableStateOf("") }
    var newMilestoneTitle by remember { mutableStateOf("") }
    var showAddEntry by remember { mutableStateOf(false) }
    var showAddMilestone by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete lab?", fontWeight = FontWeight.Bold) },
            text = { Text("This will remove \"${lab?.name}\" and all its data.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            deleting = true
                            repository.labs.delete(labId)
                            deleting = false
                            showDeleteDialog = false
                            onDeleted()
                        }
                    },
                    enabled = !deleting
                ) { Text("Delete", color = colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddEntry) {
        AlertDialog(
            onDismissRequest = { showAddEntry = false; newEntryContent = "" },
            title = { Text("New entry", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newEntryContent,
                    onValueChange = { newEntryContent = it },
                    label = { Text("What did you work on?") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(BreakRadius.md.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newEntryContent.isNotBlank()) {
                            scope.launch {
                                repository.labs.insertEntry(
                                    LabEntry(
                                        id = uuid4().toString(),
                                        labId = labId,
                                        content = newEntryContent.trim(),
                                        createdAt = Clock.System.now()
                                    )
                                )
                            }
                            newEntryContent = ""
                            showAddEntry = false
                        }
                    },
                    enabled = newEntryContent.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddEntry = false; newEntryContent = "" }) { Text("Cancel") }
            }
        )
    }

    if (showAddMilestone) {
        AlertDialog(
            onDismissRequest = { showAddMilestone = false; newMilestoneTitle = "" },
            title = { Text("New milestone", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newMilestoneTitle,
                    onValueChange = { newMilestoneTitle = it },
                    label = { Text("Milestone title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(BreakRadius.md.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newMilestoneTitle.isNotBlank()) {
                            scope.launch {
                                repository.labs.insertMilestone(
                                    Milestone(
                                        id = uuid4().toString(),
                                        labId = labId,
                                        title = newMilestoneTitle.trim(),
                                        completedAt = Clock.System.now()
                                    )
                                )
                            }
                            newMilestoneTitle = ""
                            showAddMilestone = false
                        }
                    },
                    enabled = newMilestoneTitle.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddMilestone = false; newMilestoneTitle = "" }) { Text("Cancel") }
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
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                Row {
                    IconButton(onClick = { showAddMilestone = true }) {
                        Icon(Icons.Rounded.Flag, "Add milestone", tint = colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showAddEntry = true }) {
                        Icon(Icons.Rounded.EditNote, "Add entry", tint = colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Rounded.Delete, "Delete", tint = colorScheme.error)
                    }
                }
            }
        }

        item {
            lab?.let { l ->
                Column {
                    Text(
                        l.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                    Spacer(Modifier.height(BreakSpacing.xs.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                    ) {
                        val statusColor = when (l.status) {
                            LabStatus.IDEA -> colorScheme.outline
                            LabStatus.ATTEMPTING -> BreakColors.stateLearning
                            LabStatus.LANDED -> BreakColors.actionHard
                            LabStatus.CLEAN -> BreakColors.success
                        }
                        Surface(
                            shape = RoundedCornerShape(BreakRadius.sm.dp),
                            color = statusColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                l.status.dbValue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold, color = statusColor
                                )
                            )
                        }
                        Text(
                            l.labType.dbValue,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Milestones",
                action = {
                    TextButton(onClick = { showAddMilestone = true }) { Text("Add") }
                }
            )
        }

        if (milestones.isEmpty()) {
            item {
                Text(
                    "No milestones yet. Add one to track progress.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            items(milestones) { m ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                        Icon(Icons.Rounded.CheckCircle, null, tint = BreakColors.success, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(BreakSpacing.sm.dp))
                        Text(m.title, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            scope.launch { repository.labs.deleteMilestone(m.id) }
                        }) {
                            Icon(Icons.Rounded.Close, "Remove", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Entries",
                action = {
                    TextButton(onClick = { showAddEntry = true }) { Text("Add") }
                }
            )
        }

        if (entries.isEmpty()) {
            item {
                Text(
                    "No entries yet. Log your training sessions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            items(entries) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(BreakSpacing.md.dp)
                    ) {
                        Text(entry.content, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(BreakSpacing.xxs.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatTimestamp(entry.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            IconButton(onClick = {
                                scope.launch { repository.labs.deleteEntry(entry.id) }
                            }) {
                                Icon(Icons.Rounded.Close, "Remove", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(BreakSpacing.md.dp)) }
    }
}

private fun formatTimestamp(instant: kotlinx.datetime.Instant): String {
    val now = Clock.System.now()
    val diff = now - instant
    return when {
        diff.inWholeMinutes < 1 -> "just now"
        diff.inWholeMinutes < 60 -> "${diff.inWholeMinutes}m ago"
        diff.inWholeHours < 24 -> "${diff.inWholeHours}h ago"
        diff.inWholeDays < 7 -> "${diff.inWholeDays}d ago"
        else -> "${diff.inWholeDays / 7}w ago"
    }
}
