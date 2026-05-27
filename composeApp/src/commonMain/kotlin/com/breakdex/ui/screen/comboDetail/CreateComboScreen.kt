package com.breakdex.ui.screen.comboDetail

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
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
import com.breakdex.domain.model.Combo
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.Move
import com.breakdex.ui.component.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateComboScreen(
    editComboId: String? = null,
    onBack: () -> Unit = {},
    onSaved: (String) -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val isEditing = editComboId != null

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    val existingCombo by remember(editComboId) {
        if (editComboId != null) repository.getComboById(editComboId)
        else kotlinx.coroutines.flow.flowOf<Combo?>(null)
    }.collectAsState(initial = null)
    val existingMoves by remember(editComboId) {
        if (editComboId != null) repository.getComboMoves(editComboId)
        else kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    var name by remember(editComboId, existingCombo) {
        mutableStateOf(existingCombo?.name ?: "")
    }
    var notes by remember(editComboId, existingCombo) {
        mutableStateOf(existingCombo?.notes ?: "")
    }
    var selectedMoveIds by remember(editComboId, existingMoves) {
        mutableStateOf(existingMoves.map { it.moveId })
    }
    var moveSearchQuery by remember { mutableStateOf("") }
    var showMovePicker by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    val availableMoves = remember(allMoves, selectedMoveIds) {
        allMoves.filter { it.id !in selectedMoveIds }
    }
    val filteredAvailable = remember(availableMoves, moveSearchQuery) {
        if (moveSearchQuery.isBlank()) availableMoves
        else availableMoves.filter { it.name.contains(moveSearchQuery, ignoreCase = true) }
    }
    val selectedMoves = remember(allMoves, selectedMoveIds) {
        selectedMoveIds.mapNotNull { id -> allMoves.find { it.id == id } }
    }

    fun save() {
        if (name.isBlank()) return
        scope.launch {
            saving = true
            val comboId = editComboId ?: uuid4().toString()
            val combo = Combo(
                id = comboId,
                name = name.trim(),
                notes = notes.trim().ifBlank { null }
            )
            if (isEditing) {
                repository.combos.update(combo)
                repository.combos.clearMoves(comboId)
            } else {
                repository.insertCombo(combo)
            }
            selectedMoveIds.forEachIndexed { index, moveId ->
                repository.insertComboMove(comboId, moveId, index)
            }
            saving = false
            onSaved(comboId)
        }
    }

    if (showMovePicker) {
        AlertDialog(
            onDismissRequest = { showMovePicker = false },
            title = { Text("Add moves", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.heightIn(max = 400.dp)) {
                    OutlinedTextField(
                        value = moveSearchQuery,
                        onValueChange = { moveSearchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search moves…") },
                        singleLine = true,
                        shape = RoundedCornerShape(BreakRadius.md.dp)
                    )
                    Spacer(Modifier.height(BreakSpacing.sm.dp))
                    if (filteredAvailable.isEmpty()) {
                        Text(
                            "No moves available",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn {
                            itemsIndexed(filteredAvailable) { _, move ->
                                Surface(
                                    onClick = {
                                        selectedMoveIds = selectedMoveIds + move.id
                                        moveSearchQuery = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(BreakRadius.sm.dp),
                                    color = colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(BreakSpacing.sm.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(BreakSpacing.xs.dp))
                                        Text(move.name, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                Spacer(Modifier.height(BreakSpacing.xxs.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMovePicker = false }) {
                    Text("Done")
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
                    Icon(Icons.Rounded.Close, "Cancel")
                }
                Text(
                    if (isEditing) "Edit Combo" else "New Combo",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(
                    onClick = { save() },
                    enabled = name.isNotBlank() && !saving
                ) {
                    Text(if (isEditing) "Save" else "Create")
                }
            }
        }

        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Combo name") },
                singleLine = true,
                shape = RoundedCornerShape(BreakRadius.md.dp)
            )
        }

        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(BreakRadius.md.dp)
            )
        }

        item {
            SectionHeader(
                title = "Steps (${selectedMoves.size})",
                action = {
                    TextButton(onClick = { showMovePicker = true }) {
                        Text("Add moves")
                    }
                }
            )
        }

        if (selectedMoves.isEmpty()) {
            item {
                Text(
                    "Tap \"Add moves\" to build your combo sequence",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            itemsIndexed(selectedMoves) { index, move ->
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
                        Surface(
                            shape = RoundedCornerShape(BreakRadius.sm.dp),
                            color = colorScheme.primaryContainer,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.width(BreakSpacing.sm.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                move.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            StatePill(state = move.learningState)
                        }

                        Row {
                            if (index > 0) {
                                IconButton(onClick = {
                                    selectedMoveIds = selectedMoveIds.toMutableList().also {
                                        val item = it.removeAt(index)
                                        it.add(index - 1, item)
                                    }
                                }) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, "Move up", modifier = Modifier.size(20.dp))
                                }
                            }
                            if (index < selectedMoves.lastIndex) {
                                IconButton(onClick = {
                                    selectedMoveIds = selectedMoveIds.toMutableList().also {
                                        val item = it.removeAt(index)
                                        it.add(index + 1, item)
                                    }
                                }) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, "Move down", modifier = Modifier.size(20.dp))
                                }
                            }
                            IconButton(onClick = {
                                selectedMoveIds = selectedMoveIds.filter { it != move.id }
                            }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    "Remove",
                                    modifier = Modifier.size(20.dp),
                                    tint = colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(BreakSpacing.lg.dp))
            PrimaryButton(
                label = if (isEditing) "Save changes" else "Create combo",
                onClick = { save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && !saving
            )
        }
    }
}
