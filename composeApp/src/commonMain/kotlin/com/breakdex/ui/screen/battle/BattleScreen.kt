package com.breakdex.ui.screen.battle

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.*
import com.breakdex.domain.state.BattleEvent
import com.breakdex.domain.state.BattleMachine
import com.breakdex.domain.state.BattleState
import com.breakdex.ui.component.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.koin.compose.koinInject

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun BattleScreen(
    onBack: () -> Unit = {},
    onComplete: (BattleResult) -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val machine = remember { BattleMachine() }
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    val battleState by machine.state.collectAsState()

    var difficulty by remember { mutableStateOf(BattleDifficulty.MEDIUM) }
    var durationSeconds by remember { mutableStateOf(120) }
    var movesForBattle by remember { mutableStateOf<List<Move>>(emptyList()) }

    var elapsedDisplay by remember { mutableStateOf(0) }
    var remainingDisplay by remember { mutableStateOf(0) }

    LaunchedEffect(battleState) {
        when (val s = battleState) {
            is BattleState.Active -> {
                elapsedDisplay = s.elapsedSeconds
                remainingDisplay = s.remainingSeconds
            }
            is BattleState.Results -> {
                machine.cancelTimer()
                val result = BattleResult(
                    id = uuid4().toString(),
                    score = s.score,
                    movesReviewed = s.totalMoves,
                    difficulty = s.difficulty,
                    longestStreak = s.longestStreak,
                    durationSeconds = s.durationSeconds,
                    completedAt = Clock.System.now()
                )
                repository.battleResults.insert(result)
                delay(800)
                onComplete(result)
            }
            else -> {}
        }
    }

    AnimatedContent(
        targetState = battleState,
        transitionSpec = { fadeIn() with fadeOut() }
    ) { state ->
        when (state) {
            is BattleState.Idle -> PreBattleConfig(
                difficulty = difficulty,
                onDifficultyChange = { difficulty = it },
                durationSeconds = durationSeconds,
                onDurationChange = { durationSeconds = it },
                moveCount = allMoves.size,
                onStart = {
                    val moves = allMoves.shuffled().take(20)
                    movesForBattle = moves
                    machine.send(BattleEvent.Start(moves.size, durationSeconds, difficulty))
                    machine.send(BattleEvent.Begin)
                    machine.startTimer(scope)
                },
                onBack = onBack
            )
            is BattleState.Ready -> {
                LaunchedEffect(Unit) {
                    machine.send(BattleEvent.Begin)
                    machine.startTimer(scope)
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is BattleState.Active -> ActiveBattle(
                state = state,
                moves = movesForBattle,
                elapsedSeconds = elapsedDisplay,
                remainingSeconds = remainingDisplay,
                onScore = { correct ->
                    machine.send(BattleEvent.Score(correct))
                    machine.startScoringAutoAdvance(scope)
                },
                onTimeUp = { machine.send(BattleEvent.TimeUp) }
            )
            is BattleState.Scoring -> ScoringFeedback(
                state = state,
                moveName = movesForBattle.getOrNull(state.currentMoveIndex)?.name ?: ""
            )
            is BattleState.Results -> BattleResults(
                state = state,
                onDismiss = { machine.send(BattleEvent.Dismiss) }
            )
        }
    }
}

@Composable
private fun PreBattleConfig(
    difficulty: BattleDifficulty,
    onDifficultyChange: (BattleDifficulty) -> Unit,
    durationSeconds: Int,
    onDurationChange: (Int) -> Unit,
    moveCount: Int,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, "Back")
                }
                Text(
                    "Battle",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(BreakSpacing.lg.dp),
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Rounded.Speed,
                            null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(BreakSpacing.sm.dp))
                        Column {
                            Text("Difficulty", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Choose your challenge level",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp)
                    ) {
                        BattleDifficulty.entries.forEach { d ->
                            FilterChip(
                                selected = difficulty == d,
                                onClick = { onDifficultyChange(d) },
                                label = { Text(d.displayText) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(BreakSpacing.lg.dp),
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Timer,
                            null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(BreakSpacing.sm.dp))
                        Column {
                            Text("Duration", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Time limit per battle",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp)
                    ) {
                        listOf(60 to "1m", 120 to "2m", 180 to "3m", 300 to "5m").forEach { (secs, label) ->
                            FilterChip(
                                selected = durationSeconds == secs,
                                onClick = { onDurationChange(secs) },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BreakSpacing.sm.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "20",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    )
                    Text(
                        "moves per round",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            PrimaryButton(
                label = "Start Battle",
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                enabled = moveCount >= 4
            )
            if (moveCount < 4) {
                Text(
                    "Add at least 4 moves to battle",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error,
                    modifier = Modifier.padding(top = BreakSpacing.xs.dp)
                )
            }
        }
    }
}

@Composable
private fun ActiveBattle(
    state: BattleState.Active,
    moves: List<Move>,
    elapsedSeconds: Int,
    remainingSeconds: Int,
    onScore: (Boolean) -> Unit,
    onTimeUp: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val progress = if (state.totalMoves > 0) state.currentMoveIndex.toFloat() / state.totalMoves else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(BreakSpacing.screen.dp),
        verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = colorScheme.primary,
            trackColor = colorScheme.surfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimerRing(remainingSeconds = remainingSeconds, totalSeconds = state.totalMoves * 6)
            BattleStat(label = "Score", value = "${state.score}")
            BattleStat(label = "Streak", value = "${state.streak}")
        }

        Spacer(Modifier.height(BreakSpacing.lg.dp))

        val currentMove = moves.getOrNull(state.currentMoveIndex)
        if (currentMove != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BreakSpacing.xl.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.lg.dp)
                ) {
                    Text(
                        "MOVE ${state.currentMoveIndex + 1} / ${state.totalMoves}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colorScheme.onSurfaceVariant
                        )
                    )

                    Text(
                        currentMove.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                    ) {
                        StatePill(state = currentMove.learningState)
                        if (currentMove.category != "default") {
                            Text(
                                currentMove.category,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp)
        ) {
            PrimaryButton(
                label = "Miss",
                onClick = { onScore(false) },
                modifier = Modifier.weight(1f),
                variant = ButtonVariant.DESTRUCTIVE
            )
            PrimaryButton(
                label = "Got It",
                onClick = { onScore(true) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TimerRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val fraction = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
    val ringColor = when {
        fraction > 0.5f -> BreakColors.success
        fraction > 0.25f -> BreakColors.actionHard
        else -> BreakColors.error
    }

    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(72.dp)) {
            val strokeWidth = 6.dp.toPx()
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction,
                useCenter = false,
                style = Stroke(strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(size.width - strokeWidth, size.height - strokeWidth)
            )
        }
        Text(
            "${remainingSeconds}s",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ringColor
            )
        )
    }
}

@Composable
private fun BattleStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ScoringFeedback(
    state: BattleState.Scoring,
    moveName: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val (statusText, statusColor) = if (state.isCorrect) {
        "Correct!" to BreakColors.success
    } else {
        "Missed" to BreakColors.error
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(BreakSpacing.screen.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            if (state.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
            null,
            modifier = Modifier.size(64.dp),
            tint = statusColor
        )

        Spacer(Modifier.height(BreakSpacing.md.dp))

        Text(
            statusText,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
        )

        Spacer(Modifier.height(BreakSpacing.sm.dp))

        Text(
            moveName,
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(BreakSpacing.lg.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(BreakSpacing.lg.dp)) {
            BattleStat(label = "Score", value = "${state.score}")
            BattleStat(label = "Streak", value = "${state.streak}")
        }
    }
}

@Composable
private fun BattleResults(
    state: BattleState.Results,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = BreakSpacing.screen.dp,
            end = BreakSpacing.screen.dp,
            top = BreakSpacing.xxl.dp,
            bottom = BreakSpacing.xxl.dp
        ),
        verticalArrangement = Arrangement.spacedBy(BreakSpacing.md.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Icon(
                Icons.Rounded.EmojiEvents,
                null,
                modifier = Modifier.size(72.dp),
                tint = goldColor
            )
        }

        item {
            Text(
                "Battle Complete",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BreakSpacing.xl.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultStat(label = "Score", value = "${state.score}/${state.totalMoves}")
                    ResultStat(label = "Accuracy", value = "${state.accuracyPercent}%")
                    ResultStat(label = "Streak", value = "${state.longestStreak}")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BreakSpacing.lg.dp),
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp)
                ) {
                    ResultRow(label = "Difficulty", value = state.difficulty.displayText)
                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.2f))
                    ResultRow(label = "Duration", value = "${state.durationSeconds}s")
                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.2f))
                    ResultRow(label = "Correct", value = "${state.correctCount}")
                    HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.2f))
                    ResultRow(label = "Best streak", value = "${state.longestStreak}")
                }
            }
        }

        item {
            Spacer(Modifier.height(BreakSpacing.md.dp))
            PrimaryButton(
                label = "Done",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(BreakSpacing.sm.dp))
            GhostButton(
                label = "Battle Again",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

private val goldColor = Color(0xFFD4A017)
