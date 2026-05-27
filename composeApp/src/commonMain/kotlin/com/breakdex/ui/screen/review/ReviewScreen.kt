package com.breakdex.ui.screen.review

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import kotlin.math.roundToInt
import com.breakdex.design.*
import com.breakdex.domain.fsrs.FsrsScheduler
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject

@Composable
fun ReviewScreen(
    onNavigateToBattle: () -> Unit = {},
    onNavigateToParty: () -> Unit = {},
    onNavigateToDecks: () -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val scheduler = koinInject<FsrsScheduler>()
    val scope = rememberCoroutineScope()

    var sessionActive by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<ReviewableItemWithCard>>(emptyList()) }
    var currentIndex by remember { mutableStateOf(0) }
    var completed by remember { mutableStateOf(false) }
    var assessmentVisible by remember { mutableStateOf(false) }
    var intervals by remember { mutableStateOf<Map<ReviewRating, String>?>(null) }
    var showStatePicker by remember { mutableStateOf(false) }
    var showVideoPicker by remember { mutableStateOf(false) }

    val dueCards by repository.getDueCards().collectAsState(initial = emptyList())
    val reviewItems = remember(dueCards) { dueCards.map { it.toReviewableItem } }

    LaunchedEffect(Unit) {
        items = reviewItems.shuffled().take(20)
    }

    LaunchedEffect(currentIndex) {
        if (items.isNotEmpty() && currentIndex < items.size) {
            val item = items[currentIndex]
            kotlinx.coroutines.withContext(Dispatchers.Default) {
                val card = repository.ensureCard(item.item.entityId, item.item.entityType)
                val previews = scheduler.previewIntervals(card)
                intervals = previews.mapValues { e ->
                    val d = e.value
                    when {
                        d < 1.0 / 24.0 -> "<1m"
                        d < 1.0 / 6.0 -> "${(d * 24 * 60).toInt()}m"
                        d < 1.0 -> "${(d * 24).toInt()}h"
                        d < 30.0 -> "${d.toInt()}d"
                        else -> "${(d / 3.0).roundToInt() / 10.0}mo"
                    }
                }
            }
        }
    }

    if (!sessionActive) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = BreakSpacing.screen.dp,
                end = BreakSpacing.screen.dp,
                top = BreakSpacing.xxl.dp,
                bottom = BreakSpacing.xxl.dp
            ),
            verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
        ) {
            item {
                Text(
                    "Drill",
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(BreakSpacing.xs.dp))
                Text(
                    "${reviewItems.size} cards due for review",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            if (reviewItems.isEmpty()) {
                item {
                    EmptyState(
                        icon = {
                            Icon(
                                Icons.Rounded.CheckCircle, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(56.dp)
                            )
                        },
                        title = "All caught up",
                        subtitle = "No cards due right now. Check back later."
                    )
                }
            } else {
                item {
                    PrimaryButton(
                        label = "Start Session",
                        onClick = {
                            items = reviewItems.shuffled().take(20)
                            currentIndex = 0
                            completed = false
                            assessmentVisible = false
                            sessionActive = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item { SectionHeader("Quick Actions") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToBattle() },
                        shape = RoundedCornerShape(BreakRadius.md.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(BreakSpacing.md.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.SportsKabaddi,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.height(BreakSpacing.xxs.dp))
                            Text(
                                "Battle Mode",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToParty() },
                        shape = RoundedCornerShape(BreakRadius.md.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(BreakSpacing.md.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.Casino,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.height(BreakSpacing.xxs.dp))
                            Text(
                                "Party Mode",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateToDecks() },
                        shape = RoundedCornerShape(BreakRadius.md.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(BreakSpacing.md.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.Folder,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.height(BreakSpacing.xxs.dp))
                            Text(
                                "Decks",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }
    } else if (completed) {
        Column(
            modifier = Modifier.fillMaxSize().padding(BreakSpacing.screen.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(64.dp),
                color = BreakColors.actionGood.copy(alpha = 0.10f),
                modifier = Modifier.size(96.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, null, tint = BreakColors.actionGood, modifier = Modifier.size(48.dp))
                }
            }
            Spacer(Modifier.height(BreakSpacing.lg.dp))
            Text("Great work!", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(BreakSpacing.sm.dp))
            Text("All ${items.size} cards reviewed", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
            Spacer(Modifier.height(BreakSpacing.xl.dp))
            PrimaryButton(
                label = "Review Again",
                onClick = {
                    items = reviewItems.shuffled().take(20)
                    currentIndex = 0
                    completed = false
                    assessmentVisible = false
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(BreakSpacing.sm.dp))
            TextButton(onClick = { sessionActive = false }) {
                Text("Back to Drill", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
    } else {
        val item = items[currentIndex]
        val colorScheme = MaterialTheme.colorScheme

        Column(
            modifier = Modifier.fillMaxSize()
                .padding(horizontal = BreakSpacing.screen.dp)
                .padding(top = BreakSpacing.lg.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / items.size },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = BreakColors.accent,
                trackColor = colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(BreakSpacing.sm.dp))
            Text("${currentIndex + 1} / ${items.size}",
                style = MaterialTheme.typography.labelMedium.copy(color = colorScheme.onSurfaceVariant))

            Spacer(Modifier.weight(1f))

            Surface(
                modifier = Modifier.fillMaxWidth().aspectRatio(9f / 16f).weight(4f),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                color = colorScheme.surfaceVariant,
                tonalElevation = 0.dp,
                shadowElevation = 2.dp
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if (item.item.videoPath != null) Icons.Rounded.PlayCircle else Icons.Rounded.VideocamOff,
                            null, tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(BreakSpacing.md.dp))
                        Text(item.item.displayName,
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = colorScheme.onSurface))
                        if (item.item.category != null) {
                            Spacer(Modifier.height(BreakSpacing.xs.dp))
                            Text(item.item.category!!, style = MaterialTheme.typography.bodySmall.copy(color = colorScheme.onSurfaceVariant))
                        }
                        Spacer(Modifier.height(BreakSpacing.sm.dp))
                        StatePill(item.learningState)
                    }
                }
            }

            Spacer(Modifier.height(BreakSpacing.sm.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = { showStatePicker = true }) {
                    Icon(Icons.Rounded.Label, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("State", style = MaterialTheme.typography.labelSmall)
                }
                TextButton(onClick = { showVideoPicker = true }) {
                    Icon(Icons.Rounded.Videocam, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Video", style = MaterialTheme.typography.labelSmall)
                }
            }

            if (showStatePicker) {
                AlertDialog(
                    onDismissRequest = { showStatePicker = false },
                    title = { Text("Set Learning State", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)) {
                            Text("Manually override the learning state for \"${item.item.displayName}\"")
                            LearningState.entries.forEach { state ->
                                Surface(
                                    onClick = {
                                        scope.launch {
                                            if (item.item is ReviewableMove) {
                                                val move = (item.item as ReviewableMove).move
                                                repository.updateMove(move.copy(learningState = state))
                                            }
                                        }
                                        showStatePicker = false
                                    },
                                    shape = RoundedCornerShape(BreakRadius.sm.dp),
                                    color = colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(BreakSpacing.sm.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatePill(state = state)
                                        Spacer(Modifier.weight(1f))
                                        if (item.learningState == state) {
                                            Icon(Icons.Rounded.Check, null, tint = colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showStatePicker = false }) { Text("Cancel") }
                    }
                )
            }

            VideoPickerSheet(
                visible = showVideoPicker,
                onDismiss = { showVideoPicker = false },
                onSourceSelected = { source ->
                    showVideoPicker = false
                }
            )

            Spacer(Modifier.weight(1f))

            if (assessmentVisible) {
                RatingButtonRow(
                    onRate = { rating ->
                        scope.launch {
                            val entityId = item.item.entityId
                            val entityType = item.item.entityType
                            val result = repository.processReview(entityId, rating, entityType)
                            repository.insertReview(Review(
                                id = uuid4().toString(), rating = rating,
                                reviewType = if (entityType == "combo") ReviewType.COMBO else ReviewType.MOVE,
                                moveId = if (entityType == "move") entityId else null,
                                comboId = if (entityType == "combo") entityId else null,
                                entityIdSnapshot = entityId, entityType = entityType,
                                entityDisplayName = item.item.displayName,
                                entityCategory = item.item.category,
                                fsrsPreState = result.preState, fsrsPostState = result.postState
                            ))
                            if (currentIndex < items.size - 1) { currentIndex++; assessmentVisible = false }
                            else completed = true
                        }
                    },
                    intervals = intervals,
                    modifier = Modifier.padding(bottom = BreakSpacing.lg.dp)
                )
            } else {
                Column(modifier = Modifier.padding(bottom = BreakSpacing.lg.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Watch the clip, then move to assessment.",
                        style = MaterialTheme.typography.bodySmall.copy(color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center))
                    Spacer(Modifier.height(BreakSpacing.sm.dp))
                    PrimaryButton(label = "Assess", onClick = { assessmentVisible = true }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
