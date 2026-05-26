package com.breakdex.ui.screen.moveDetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import kotlin.math.roundToInt
import org.koin.compose.koinInject

@Composable
fun MoveDetailScreen(moveId: String) {
    val repository = koinInject<BreakdexRepository>()
    val scheduler = koinInject<FsrsScheduler>()

    val move by repository.getMoveById(moveId).collectAsState(initial = null)
    val card by repository.getFsrsCard(moveId).collectAsState(initial = null)
    val reviews by repository.getRecentReviews(20).collectAsState(initial = emptyList())

    val moveReviews = remember(reviews, moveId) {
        reviews.filter { it.moveId == moveId }
    }

    val coefficients = remember(card) {
        card?.let { c ->
            val retrievability = scheduler.getRetrievability(c)
            SrsCoefficients(
                stability = c.stability,
                difficulty = c.difficulty,
                retrievability = retrievability,
                intervalDays = 0.0,
                reps = c.reps,
                lapses = c.lapses,
                fsrsState = c.fsrsState
            )
        }
    }

    move?.let { m ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = BreakSpacing.screen.dp,
                    end = BreakSpacing.screen.dp,
                    top = BreakSpacing.xxl.dp,
                    bottom = BreakSpacing.xxl.dp
                )
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        m.name,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(BreakSpacing.xxs.dp))
                    Text(
                        m.category,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                StatePill(m.learningState)
            }

            Spacer(Modifier.height(BreakSpacing.lg.dp))

            // Video placeholder
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (m.videoPath != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.PlayCircle,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(BreakSpacing.xs.dp))
                            Text(
                                "Video available",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            )
                        }
                    } else {
                        Icon(
                            Icons.Rounded.VideocamOff,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            // Count
            if (m.moveCount > 0) {
                Spacer(Modifier.height(BreakSpacing.md.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Repeat,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(BreakSpacing.xs.dp))
                    Text(
                        "${m.moveCount}-count",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            // FSRS stats
            if (coefficients != null) {
                Spacer(Modifier.height(BreakSpacing.lg.dp))
                SectionHeader("Memory Stats")

                Surface(
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 1.dp
                ) {
                    Column(Modifier.padding(BreakSpacing.md.dp)) {
                        FsrsStatRow("State", coefficients!!.stateLabel)
                        FsrsStatRow("Stability", coefficients!!.stabilityFormatted)
                        FsrsStatRow("Difficulty", "${(coefficients!!.difficulty * 10).roundToInt() / 10.0}")
                        FsrsStatRow("Retrievability", "${(coefficients!!.retrievability * 100).toInt()}%")
                        FsrsStatRow("Reps", "${coefficients!!.reps}")
                        FsrsStatRow("Lapses", "${coefficients!!.lapses}")
                    }
                }
            }

            // Notes
            if (!m.notes.isNullOrBlank()) {
                Spacer(Modifier.height(BreakSpacing.lg.dp))
                SectionHeader("Notes")
                Surface(
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 1.dp
                ) {
                    Text(
                        m.notes,
                        modifier = Modifier.padding(BreakSpacing.md.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Review history
            if (moveReviews.isNotEmpty()) {
                Spacer(Modifier.height(BreakSpacing.lg.dp))
                SectionHeader("Recent Reviews (${moveReviews.size})")
                moveReviews.take(10).forEach { review ->
                    ReviewHistoryRow(review)
                }
            }

            Spacer(Modifier.height(BreakSpacing.xxl.dp))
        }
    }
}

@Composable
private fun FsrsStatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = BreakSpacing.xxs.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun ReviewHistoryRow(review: Review) {
    val color = ratingColor(review.rating)
    Surface(
        shape = RoundedCornerShape(BreakRadius.sm.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = BreakSpacing.sm.dp, vertical = BreakSpacing.xs.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(BreakRadius.sm.dp),
                color = color.copy(alpha = 0.12f)
            ) {
                Text(
                    review.rating.displayText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                review.reviewType.dbValue,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            )
        }
    }
}
