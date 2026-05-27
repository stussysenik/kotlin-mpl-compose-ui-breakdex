package com.breakdex.ui.screen.comboList

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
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
import com.breakdex.domain.model.Combo
import com.breakdex.ui.component.*
import org.koin.compose.koinInject

@Composable
fun ComboListScreen(
    onComboClick: (String) -> Unit = {},
    onCreateCombo: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val combos by repository.getAllCombos().collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(combos, searchQuery) {
        if (searchQuery.isBlank()) combos
        else combos.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = BreakSpacing.screen.dp,
            end = BreakSpacing.screen.dp,
            top = BreakSpacing.lg.dp,
            bottom = BreakSpacing.xxl.dp
        ),
        verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, "Back")
                    }
                    Text(
                        "Combos",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                }
                FilledTonalIconButton(onClick = onCreateCombo) {
                    Icon(Icons.Rounded.Add, "Create combo")
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search combos…") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(BreakRadius.md.dp)
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Rounded.Link, null, modifier = Modifier.size(48.dp), tint = colorScheme.onSurfaceVariant.copy(alpha = 0.4f)) },
                    title = if (searchQuery.isNotBlank()) "No combos match \"$searchQuery\"" else "No combos yet",
                    subtitle = if (searchQuery.isBlank()) "Chain moves together into sequences" else null,
                    action = if (searchQuery.isBlank()) ({
                        SecondaryButton("Create combo", onClick = onCreateCombo)
                    }) else null
                )
            }
        } else {
            items(filtered, key = { it.id }) { combo ->
                ComboListItem(
                    combo = combo,
                    onClick = { onComboClick(combo.id) }
                )
            }
        }
    }
}

@Composable
private fun ComboListItem(
    combo: Combo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakRadius.md.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Link,
                        null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(BreakSpacing.sm.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    combo.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!combo.notes.isNullOrBlank()) {
                    Text(
                        combo.notes,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                Icons.Rounded.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    }
}
