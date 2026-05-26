package com.breakdex.ui.screen.home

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import org.koin.compose.koinInject

data class HomeScreenState(
    val moves: List<Move> = emptyList(),
    val categories: List<String> = emptyList(),
    val combos: List<Combo> = emptyList(),
    val dueCount: Int = 0,
    val totalCount: Int = 0,
    val reviewItems: List<ReviewableItemWithCard> = emptyList(),
    val onMoveClick: (String) -> Unit = {},
    val onComboClick: (String) -> Unit = {},
    val onCategoryClick: (String) -> Unit = {},
    val onStartReview: () -> Unit = {},
    val onNavigateToStats: () -> Unit = {},
    val onNavigateToFlow: () -> Unit = {}
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeScreenState,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = BreakSpacing.screen.dp,
            end = BreakSpacing.screen.dp,
            top = BreakSpacing.lg.dp,
            bottom = BreakSpacing.xxl.dp
        ),
        verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Arsenal",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                    Spacer(Modifier.height(BreakSpacing.xs.dp))
                    Text(
                        "${state.totalCount} moves and combos in your library",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colorScheme.onSurfaceVariant
                        )
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = state.onNavigateToStats) {
                        Icon(
                            Icons.Rounded.BarChart,
                            "Stats",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = state.onNavigateToFlow) {
                        Icon(
                            Icons.Rounded.Hub,
                            "Flow",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Due review card
        if (state.dueCount > 0) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { state.onStartReview() },
                    shape = RoundedCornerShape(BreakRadius.lg.dp),
                    color = BreakColors.accent.copy(alpha = 0.06f),
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(BreakSpacing.lg.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Loop,
                            null,
                            tint = BreakColors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(BreakSpacing.md.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "$state.dueCount due for review",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = BreakColors.accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                "Tap to start drilling",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = BreakColors.accent.copy(alpha = 0.7f)
                                )
                            )
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            null,
                            tint = BreakColors.accent.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Categories
        if (state.categories.isNotEmpty()) {
            item { SectionHeader("Categories") }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                ) {
                    items(state.categories) { category ->
                        FilterChip(
                            selected = false,
                            onClick = { state.onCategoryClick(category) },
                            label = {
                                Text(
                                    category,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colorScheme.surfaceVariant,
                                labelColor = colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        // Recent moves
        item { SectionHeader("Recent Moves") }
        items(state.moves.take(12), key = { it.id }) { move ->
            MoveRow(
                move = move,
                onClick = { state.onMoveClick(move.id) }
            )
        }

        // Combos
        if (state.combos.isNotEmpty()) {
            item { SectionHeader("Combos") }
            items(state.combos.take(8), key = { it.id }) { combo ->
                ComboRow(
                    combo = combo,
                    onClick = { state.onComboClick(combo.id) }
                )
            }
        }

        // Quick Actions
        item { SectionHeader("Quick Actions") }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { state.onNavigateToStats() },
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    color = colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(BreakSpacing.md.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.BarChart,
                            null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(BreakSpacing.sm.dp))
                        Text("Stats", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { state.onNavigateToFlow() },
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    color = colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(BreakSpacing.md.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Hub,
                            null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(BreakSpacing.sm.dp))
                        Text("Flow", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Empty state
        if (state.moves.isEmpty() && state.combos.isEmpty()) {
            item {
                EmptyState(
                    icon = {
                        Icon(
                            Icons.Rounded.LibraryAdd,
                            null,
                            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(56.dp)
                        )
                    },
                    title = "Your arsenal is empty",
                    subtitle = "Add your first breakdance move from the Add tab"
                )
            }
        }
    }
}

@Composable
private fun MoveRow(move: Move, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(BreakRadius.md.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(BreakSpacing.md.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    move.name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    move.category,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            StatePill(move.learningState)
        }
    }
}

@Composable
private fun ComboRow(combo: Combo, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(BreakRadius.md.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(BreakSpacing.md.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Layers,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(BreakSpacing.sm.dp))
            Text(
                combo.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Rounded.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun HomeScreen(
    onNavigateToMove: (String) -> Unit = {},
    onNavigateToCombo: (String) -> Unit = {},
    onNavigateToCategory: (String) -> Unit = {},
    onNavigateToReview: () -> Unit = {},
    onNavigateToStats: () -> Unit = {},
    onNavigateToFlow: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()

    val moves by repository.getAllMoves().collectAsState(initial = emptyList())
    val categories by repository.getAllCategories().collectAsState(initial = emptyList())
    val combos by repository.getAllCombos().collectAsState(initial = emptyList())
    val dueCards by repository.getDueCards().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var totalCount by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) { totalCount = repository.countAllMoves() }

    val reviewItems = remember(dueCards) {
        dueCards.map { it.toReviewableItem }
    }

    val state = HomeScreenState(
        moves = moves,
        categories = categories,
        combos = combos,
        dueCount = reviewItems.size,
        totalCount = totalCount.toInt() + combos.size,
        reviewItems = reviewItems,
        onMoveClick = onNavigateToMove,
        onComboClick = onNavigateToCombo,
        onCategoryClick = onNavigateToCategory,
        onStartReview = onNavigateToReview,
        onNavigateToStats = onNavigateToStats,
        onNavigateToFlow = onNavigateToFlow
    )

    HomeContent(state = state)
}
