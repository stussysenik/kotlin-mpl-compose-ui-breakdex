package com.breakdex.ui.screen.settings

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
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun ExtendedSettingsScreen(
    onBack: () -> Unit = {},
    onNavigateToAuth: () -> Unit = {},
    onNavigateToDesignSettings: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    var archivedMoves by remember { mutableStateOf<List<Move>>(emptyList()) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        archivedMoves = repository.getArchivedMoves()
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Delete all data?", fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently remove all moves, combos, reviews, and settings. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        allMoves.forEach { repository.deleteMove(it.id) }
                        showDeleteAllDialog = false
                    }
                }) { Text("Delete All", color = colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text("Cancel") }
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
                    "Settings",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                )
            }
        }

        item {
            SettingsListGroup(title = "Data & Sync") {
                ActionTile(
                    title = "Cloud Sync",
                    subtitle = "Connect to sync across devices",
                    icon = Icons.Rounded.CloudSync,
                    onClick = onNavigateToAuth
                )
                ActionTile(
                    title = "Storage",
                    subtitle = "${allMoves.size} moves, ${archivedMoves.size} archived",
                    icon = Icons.Rounded.Storage,
                    onClick = {}
                )
                ActionTile(
                    title = "Recently Deleted",
                    subtitle = "${archivedMoves.size} archived moves",
                    icon = Icons.Rounded.DeleteOutline,
                    onClick = {}
                )
            }
        }

        item {
            SettingsListGroup(title = "Customization") {
                ActionTile(
                    title = "Appearance",
                    subtitle = "Theme, colors, fonts",
                    icon = Icons.Rounded.Palette,
                    onClick = onNavigateToDesignSettings
                )
                ActionTile(
                    title = "Categories",
                    subtitle = "Manage move categories",
                    icon = Icons.Rounded.Category,
                    onClick = {}
                )
            }
        }

        item {
            SettingsListGroup(title = "Review") {
                ActionTile(
                    title = "Review Defaults",
                    subtitle = "Session size, card count, intervals",
                    icon = Icons.Rounded.Settings,
                    onClick = {}
                )
                ActionTile(
                    title = "Schedule",
                    subtitle = "Customize due dates",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = {}
                )
            }
        }

        item {
            SettingsListGroup(title = "Danger Zone") {
                ActionTile(
                    title = "Delete All Data",
                    subtitle = "Permanently remove everything",
                    icon = Icons.Rounded.DeleteForever,
                    onClick = { showDeleteAllDialog = true }
                )
            }
        }

        item { Spacer(Modifier.height(BreakSpacing.md.dp)) }
    }
}
