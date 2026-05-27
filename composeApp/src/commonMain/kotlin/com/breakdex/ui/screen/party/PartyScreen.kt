package com.breakdex.ui.screen.party

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlin.random.Random

@Composable
fun PartyScreen(
    onBack: () -> Unit = {},
    onMoveClick: (String) -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    val decks by repository.getAllDecks().collectAsState(initial = emptyList())
    val sets by repository.sets.getAll().collectAsState(initial = emptyList())

    var isCycling by remember { mutableStateOf(false) }
    var revealedMove by remember { mutableStateOf<Move?>(null) }
    var cycleSpeed by remember { mutableStateOf(500L) }
    var currentCycleIndex by remember { mutableStateOf(0) }
    var sourceDeckIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var sourceSetIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var showLocked by remember { mutableStateOf(false) }

    val candidateMoves = remember(allMoves, sourceDeckIds, sourceSetIds) {
        if (sourceDeckIds.isEmpty() && sourceSetIds.isEmpty()) allMoves
        else allMoves.filter { m ->
            sourceDeckIds.contains(m.id) || sourceSetIds.contains(m.id)
        }
    }

    val revealScale by animateFloatAsState(
        targetValue = if (revealedMove != null) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    LaunchedEffect(isCycling, candidateMoves) {
        if (isCycling && candidateMoves.isNotEmpty()) {
            var speed = 800.0
            var tick = 0
            while (isCycling) {
                currentCycleIndex = Random.nextInt(candidateMoves.size)
                tick++
                speed = (speed * 0.92).coerceAtLeast(cycleSpeed.toDouble())
                delay(speed.toLong())
                if (speed <= cycleSpeed && tick > 15) {
                    isCycling = false
                    revealedMove = candidateMoves.getOrNull(currentCycleIndex)
                    showLocked = true
                    delay(2000)
                    showLocked = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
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
                        "Party",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                }
            }

            item {
                Text(
                    "Shake your device or tap the button to discover a random move. The wheel decelerates and locks onto one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    shape = RoundedCornerShape(BreakRadius.xl.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = if (revealedMove != null) revealedMove else candidateMoves.getOrNull(currentCycleIndex),
                            transitionSpec = {
                                if (revealedMove != null) {
                                    fadeIn(animationSpec = tween(600)) + scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = 0.5f)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                                } else {
                                    fadeIn(animationSpec = tween(200)) togetherWith
                                    fadeOut(animationSpec = tween(200))
                                }
                            }
                        ) { move ->
                            if (move != null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp),
                                    modifier = Modifier.scale(revealScale)
                                ) {
                                    Icon(
                                        if (revealedMove != null && showLocked) Icons.Rounded.Lock else Icons.Rounded.Shuffle,
                                        null,
                                        modifier = Modifier.size(48.dp),
                                        tint = if (revealedMove != null) colorScheme.primary else colorScheme.outline
                                    )

                                    Text(
                                        move.name,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier.padding(horizontal = BreakSpacing.lg.dp)
                                    )

                                    StatePill(state = move.learningState)

                                    if (move.category != "default") {
                                        Text(
                                            move.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    "Add moves to get started",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (!isCycling && revealedMove == null) {
                    PrimaryButton(
                        label = "Start Discovery",
                        onClick = {
                            revealedMove = null
                            isCycling = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = candidateMoves.isNotEmpty()
                    )
                } else if (!isCycling && revealedMove != null && !showLocked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                    ) {
                        PrimaryButton(
                            label = "Go to Move",
                            onClick = { revealedMove?.let { onMoveClick(it.id) } },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            label = "Spin Again",
                            onClick = {
                                revealedMove = null
                                isCycling = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (isCycling) {
                    Text(
                        "Spinning...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Sources",
                    action = {
                        Text(
                            "${candidateMoves.size} candidates",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            item {
                Text(
                    "Select decks or sets to narrow the pool. Leave empty to use all moves.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            if (decks.isNotEmpty()) {
                items(decks) { deck ->
                    val selected = sourceDeckIds.contains(deck.id)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            sourceDeckIds = if (selected) sourceDeckIds - deck.id
                            else sourceDeckIds + deck.id
                        },
                        label = { Text(deck.name) }
                    )
                }
            }

            item { Spacer(Modifier.height(BreakSpacing.md.dp)) }
        }
    }
}
