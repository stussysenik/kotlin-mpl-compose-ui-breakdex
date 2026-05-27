package com.breakdex.ui.screen.schedule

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
import com.breakdex.domain.fsrs.FsrsScheduler
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleReviewScreen(
    onBack: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scheduler = koinInject<FsrsScheduler>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    var selectedMoveIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var rescheduleDays by remember { mutableStateOf("1") }
    var shiftDays by remember { mutableStateOf("0") }
    var dialogReschedule by remember { mutableStateOf(false) }
    var dialogShift by remember { mutableStateOf(false) }

    if (dialogReschedule) {
        AlertDialog(
            onDismissRequest = { dialogReschedule = false },
            title = { Text("Reschedule selected", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Set the next review date for selected moves to be due in:")
                    Spacer(Modifier.height(BreakSpacing.sm.dp))
                    OutlinedTextField(
                        value = rescheduleDays,
                        onValueChange = { rescheduleDays = it.filter { c -> c.isDigit() } },
                        label = { Text("Days from now") },
                        singleLine = true,
                        shape = RoundedCornerShape(BreakRadius.md.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val days = rescheduleDays.toIntOrNull() ?: 1
                        val newDue = Clock.System.now().epochSeconds + days * 86400L
                        selectedMoveIds.forEach { moveId ->
                            val card = repository.ensureCard(moveId)
                            repository.upsertFsrsCard(
                                card.copy(due = kotlinx.datetime.Instant.fromEpochSeconds(newDue))
                            )
                        }
                        selectedMoveIds = emptySet()
                        dialogReschedule = false
                    }
                }) { Text("Reschedule") }
            },
            dismissButton = {
                TextButton(onClick = { dialogReschedule = false }) { Text("Cancel") }
            }
        )
    }

    if (dialogShift) {
        AlertDialog(
            onDismissRequest = { dialogShift = false },
            title = { Text("Shift all due dates", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Shift the due date of ALL cards. Positive = delay, negative = advance.")
                    Spacer(Modifier.height(BreakSpacing.sm.dp))
                    OutlinedTextField(
                        value = shiftDays,
                        onValueChange = { shiftDays = it.filter { c -> c.isDigit() || c == '-' } },
                        label = { Text("Days to shift (±)") },
                        singleLine = true,
                        shape = RoundedCornerShape(BreakRadius.md.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val days = shiftDays.toIntOrNull() ?: 0
                        val shiftSeconds = days * 86400L
                        val dueCards = repository.getAllDueCardsSnapshot()
                        dueCards.forEach { view ->
                            val newDue = view.card.due.epochSeconds + shiftSeconds
                            repository.upsertFsrsCard(
                                view.card.copy(due = kotlinx.datetime.Instant.fromEpochSeconds(newDue))
                            )
                        }
                        dialogShift = false
                    }
                }) { Text("Shift") }
            },
            dismissButton = {
                TextButton(onClick = { dialogShift = false }) { Text("Cancel") }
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                Text(
                    "Schedule",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
            ) {
                PrimaryButton(
                    label = "Reschedule Selected",
                    onClick = {
                        if (selectedMoveIds.isNotEmpty()) dialogReschedule = true
                    },
                    modifier = Modifier.weight(1f),
                    enabled = selectedMoveIds.isNotEmpty()
                )
                SecondaryButton(
                    label = "Shift All",
                    onClick = { dialogShift = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(
                title = "All Moves",
                action = {
                    Text(
                        "${selectedMoveIds.size} selected",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.primary
                    )
                }
            )
        }

        items(allMoves) { move ->
            val selected = move.id in selectedMoveIds
            Surface(
                onClick = {
                    selectedMoveIds = if (selected) selectedMoveIds - move.id
                    else selectedMoveIds + move.id
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.md.dp),
                color = if (selected) colorScheme.primaryContainer.copy(alpha = 0.3f) else colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BreakSpacing.md.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = {
                            selectedMoveIds = if (selected) selectedMoveIds - move.id
                            else selectedMoveIds + move.id
                        }
                    )
                    Spacer(Modifier.width(BreakSpacing.xs.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(move.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        StatePill(state = move.learningState)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(BreakSpacing.md.dp)) }
    }
}
