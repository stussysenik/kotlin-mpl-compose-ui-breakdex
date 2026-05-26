package com.breakdex.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakRadius
import com.breakdex.design.BreakSpacing
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.ReviewRating

data class MasteryPreselect(
    val filterStates: Set<LearningState> = LearningState.entries.toSet(),
    val filterRating: ReviewRating? = null,
    val filterCategory: String? = null,
    val sessionSize: Int = 10
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasteryPrescreen(
    preselect: MasteryPreselect,
    availableCategories: List<String> = emptyList(),
    onPreselectChanged: (MasteryPreselect) -> Unit,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilters by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakRadius.lg.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(BreakSpacing.md.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Start Session",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = { showFilters = !showFilters }) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filters",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(BreakSpacing.xxs.dp))
                    Text("Filters")
                }
            }

            Spacer(Modifier.height(BreakSpacing.sm.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = preselect.sessionSize.toString(),
                    onValueChange = { v ->
                        v.toIntOrNull()?.let { size ->
                            if (size in 1..100) onPreselectChanged(preselect.copy(sessionSize = size))
                        }
                    },
                    label = { Text("Cards") },
                    singleLine = true,
                    modifier = Modifier.weight(0.4f)
                )

                Button(
                    onClick = onStartSession,
                    modifier = Modifier.weight(0.6f).height(56.dp),
                    shape = RoundedCornerShape(BreakRadius.md.dp)
                ) {
                    Text("Begin Review", fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = showFilters, enter = fadeIn(), exit = fadeOut()) {
                Column(modifier = Modifier.padding(top = BreakSpacing.md.dp)) {
                    Text(
                        text = "Learning States",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(BreakSpacing.xs.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)) {
                        LearningState.entries.forEach { state ->
                            val selected = state in preselect.filterStates
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val newStates = if (selected) preselect.filterStates - state
                                    else preselect.filterStates + state
                                    onPreselectChanged(preselect.copy(filterStates = newStates))
                                },
                                label = { Text(state.displayText) }
                            )
                        }
                    }

                    if (availableCategories.isNotEmpty()) {
                        Spacer(Modifier.height(BreakSpacing.sm.dp))
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(BreakSpacing.xs.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)) {
                            availableCategories.take(6).forEach { cat ->
                                val selected = cat == preselect.filterCategory
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onPreselectChanged(
                                            preselect.copy(
                                                filterCategory = if (selected) null else cat
                                            )
                                        )
                                    },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
