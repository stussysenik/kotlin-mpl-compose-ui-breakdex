package com.breakdex.ui.screen.lab

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
fun LabScreen(
    onLabClick: (String) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val labs by repository.labs.getAll().collectAsState(initial = emptyList())
    val achievements by repository.achievements.getAll().collectAsState(initial = emptyList())
    var showCreateSheet by remember { mutableStateOf(false) }
    var newLabName by remember { mutableStateOf("") }
    var newLabType by remember { mutableStateOf(LabType.PROJECT) }

    if (showCreateSheet) {
        AlertDialog(
            onDismissRequest = { showCreateSheet = false },
            title = { Text("New Lab", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)) {
                    OutlinedTextField(
                        value = newLabName,
                        onValueChange = { newLabName = it },
                        label = { Text("Lab name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(BreakRadius.md.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp)) {
                        LabType.entries.forEach { t ->
                            FilterChip(
                                selected = newLabType == t,
                                onClick = { newLabType = t },
                                label = { Text(t.dbValue) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newLabName.isNotBlank()) {
                            scope.launch {
                                repository.labs.insert(
                                    Lab(
                                        id = uuid4().toString(),
                                        name = newLabName.trim(),
                                        labType = newLabType,
                                        status = LabStatus.IDEA,
                                        createdAt = Clock.System.now(),
                                        updatedAt = Clock.System.now()
                                    )
                                )
                            }
                            newLabName = ""
                            showCreateSheet = false
                        }
                    },
                    enabled = newLabName.isNotBlank()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSheet = false }) { Text("Cancel") }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                    Text(
                        "Labs",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                }
                FilledTonalIconButton(onClick = { showCreateSheet = true }) {
                    Icon(Icons.Rounded.Add, "New lab")
                }
            }
        }

        item {
            SectionHeader(title = "Achievement Garden")
        }

        item {
            val tierCounts = remember(achievements) {
                achievements.groupingBy { it.tier }.eachCount()
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BreakSpacing.lg.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AchievementTier.entries.forEach { tier ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val emoji = when (tier) {
                                AchievementTier.SEED -> "🌱"
                                AchievementTier.SPROUTING -> "🌿"
                                AchievementTier.GROWING -> "🌳"
                                AchievementTier.MASTERED -> "⭐"
                            }
                            Text(emoji, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "${tierCounts[tier] ?: 0}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                tier.displayText,
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Projects & Sets",
                action = {
                    Text(
                        "${labs.size} labs",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            )
        }

        if (labs.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Rounded.Science, null, modifier = Modifier.size(48.dp), tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f)) },
                    title = "No labs yet",
                    subtitle = "Create labs to organize your training",
                    action = { SecondaryButton("Create lab", onClick = { showCreateSheet = true }) }
                )
            }
        } else {
            items(labs, key = { it.id }) { lab ->
                LabCard(
                    lab = lab,
                    onClick = { onLabClick(lab.id) },
                    onDelete = {
                        scope.launch { repository.labs.delete(lab.id) }
                    }
                )
            }
        }

        item {
            Spacer(Modifier.height(BreakSpacing.md.dp))
        }
    }
}

@Composable
private fun LabCard(
    lab: Lab,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusColor = when (lab.status) {
        LabStatus.IDEA -> colorScheme.outline
        LabStatus.ATTEMPTING -> BreakColors.stateLearning
        LabStatus.LANDED -> BreakColors.actionHard
        LabStatus.CLEAN -> BreakColors.success
    }

    Card(
        onClick = onClick,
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
                color = colorScheme.secondaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (lab.labType == LabType.SET) Icons.Rounded.CollectionsBookmark else Icons.Rounded.Science,
                        null,
                        tint = colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(BreakSpacing.sm.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    lab.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(BreakRadius.sm.dp),
                        color = statusColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            lab.status.dbValue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor
                            )
                        )
                    }
                    Text(
                        lab.labType.dbValue,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, "Delete", tint = colorScheme.error.copy(alpha = 0.6f))
                }
            }

            Icon(Icons.Rounded.ChevronRight, null, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
        }
    }
}
