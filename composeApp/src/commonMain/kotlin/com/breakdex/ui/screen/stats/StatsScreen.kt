package com.breakdex.ui.screen.stats

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import kotlinx.datetime.*
import org.koin.compose.koinInject

@Composable
fun StatsScreen(
    onBack: () -> Unit = {},
    onMoveClick: (String) -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val colorScheme = MaterialTheme.colorScheme

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    val dueCards by repository.getDueCards().collectAsState(initial = emptyList())
    val recentReviews by repository.getRecentReviews(50).collectAsState(initial = emptyList())
    var stats by remember { mutableStateOf<com.breakdex.data.dao.ReviewStatsData?>(null) }

    LaunchedEffect(Unit) {
        stats = repository.reviews.getStats()
    }

    val totalReviews = stats?.total ?: 0
    val stateCounts = remember(allMoves) {
        allMoves.groupingBy { it.learningState }.eachCount()
    }
    val masteryCount = stateCounts[LearningState.MASTERY]?.toLong() ?: 0
    val learningCount = stateCounts[LearningState.LEARNING]?.toLong() ?: 0
    val newCount = stateCounts[LearningState.NEW]?.toLong() ?: 0

    val topMoves = remember(allMoves, recentReviews) {
        val counts = recentReviews.groupingBy { it.entityIdSnapshot }.eachCount()
        allMoves
            .mapNotNull { m -> counts[m.id]?.let { m to it } }
            .sortedByDescending { it.second }
            .take(5)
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
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, "Back")
                }
                Text(
                    "Stats",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
            ) {
                StatCard(
                    title = "Total",
                    value = "${allMoves.size}",
                    subtitle = "moves",
                    icon = { Icon(Icons.Rounded.LibraryBooks, null, modifier = Modifier.size(20.dp)) },
                    color = colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Due",
                    value = "${dueCards.size}",
                    subtitle = "cards",
                    icon = { Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(20.dp)) },
                    color = BreakColors.actionAgain,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
            ) {
                StatCard(
                    title = "Reviews",
                    value = "$totalReviews",
                    subtitle = "total",
                    icon = { Icon(Icons.Rounded.Repeat, null, modifier = Modifier.size(20.dp)) },
                    color = BreakColors.actionHard,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Mastery",
                    value = "$masteryCount",
                    subtitle = "mastered",
                    icon = { Icon(Icons.Rounded.Star, null, modifier = Modifier.size(20.dp)) },
                    color = BreakColors.success,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(title = "Learning Distribution")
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
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                ) {
                    DistributionBar(
                        label = "New",
                        count = newCount,
                        total = allMoves.size.toLong(),
                        color = BreakColors.stateNew
                    )
                    DistributionBar(
                        label = "Learning",
                        count = learningCount,
                        total = allMoves.size.toLong(),
                        color = BreakColors.stateLearning
                    )
                    DistributionBar(
                        label = "Mastery",
                        count = masteryCount,
                        total = allMoves.size.toLong(),
                        color = BreakColors.stateMastery
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Rating Distribution")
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
                    verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
                ) {
                    RatingBar(
                        label = "Again",
                        count = stats?.againCount ?: 0,
                        total = totalReviews,
                        color = BreakColors.actionAgain
                    )
                    RatingBar(
                        label = "Hard",
                        count = stats?.hardCount ?: 0,
                        total = totalReviews,
                        color = BreakColors.actionHard
                    )
                    RatingBar(
                        label = "Good",
                        count = stats?.goodCount ?: 0,
                        total = totalReviews,
                        color = BreakColors.actionGood
                    )
                    RatingBar(
                        label = "Easy",
                        count = stats?.easyCount ?: 0,
                        total = totalReviews,
                        color = BreakColors.actionEasy
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Recent Reviews",
                action = {
                    Text(
                        "${recentReviews.size} entries",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            )
        }

        if (recentReviews.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Rounded.History, null, modifier = Modifier.size(48.dp), tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f)) },
                    title = "No reviews yet",
                    subtitle = "Complete a review session to see stats"
                )
            }
        } else {
            items(recentReviews.take(20)) { review ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(BreakSpacing.sm.dp, BreakSpacing.md.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(BreakRadius.sm.dp),
                            color = ratingBg(review.rating),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    review.rating.displayText.first().toString(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = when (review.rating) {
                                        ReviewRating.AGAIN -> BreakColors.actionAgain
                                        ReviewRating.HARD -> BreakColors.actionHard
                                        ReviewRating.GOOD -> BreakColors.actionGood
                                        ReviewRating.EASY -> BreakColors.actionEasy
                                    }
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.width(BreakSpacing.sm.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                review.entityDisplayName ?: "Unknown",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Text(
                                review.rating.displayText,
                                style = MaterialTheme.typography.bodySmall,
                                color = BreakColors.actionGood
                            )
                        }

                        Text(
                            formatTimestamp(review.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Top Moves")
        }

        if (topMoves.isEmpty()) {
            item {
                Text(
                    "Review some moves to see your top performers",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            items(topMoves) { (move, count) ->
                Surface(
                    onClick = { onMoveClick(move.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(BreakRadius.md.dp),
                    color = colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(BreakSpacing.md.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                move.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            StatePill(state = move.learningState)
                        }
                        Text(
                            "$count reviews",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(BreakSpacing.md.dp))
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(BreakRadius.lg.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(BreakSpacing.md.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompositionLocalProvider(LocalContentColor provides color) {
                    icon()
                }
                Spacer(Modifier.width(BreakSpacing.xxs.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(BreakSpacing.xs.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun DistributionBar(
    label: String,
    count: Long,
    total: Long,
    color: Color
) {
    val fraction = if (total > 0) count.toFloat() / total else 0f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(80.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction),
                shape = RoundedCornerShape(BreakRadius.sm.dp),
                color = color.copy(alpha = 0.3f)
            ) {}
            Text(
                "$count",
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = BreakSpacing.xs.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = color
            )
        }
    }
}

@Composable
private fun RatingBar(
    label: String,
    count: Long,
    total: Long,
    color: Color
) {
    val fraction = if (total > 0) count.toFloat() / total else 0f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(56.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction),
                shape = RoundedCornerShape(BreakRadius.sm.dp),
                color = color.copy(alpha = 0.25f)
            ) {}
        }
        Text(
            "$count",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.width(32.dp)
        )
    }
}

private fun formatTimestamp(instant: Instant): String {
    val now = Clock.System.now()
    val diff = now - instant
    return when {
        diff.inWholeMinutes < 1 -> "now"
        diff.inWholeMinutes < 60 -> "${diff.inWholeMinutes}m"
        diff.inWholeHours < 24 -> "${diff.inWholeHours}h"
        diff.inWholeDays < 7 -> "${diff.inWholeDays}d"
        else -> "${diff.inWholeDays / 7}w"
    }
}

private fun ratingBg(rating: ReviewRating): Color = when (rating) {
    ReviewRating.AGAIN -> BreakColors.actionAgain.copy(alpha = 0.12f)
    ReviewRating.HARD -> BreakColors.actionHard.copy(alpha = 0.12f)
    ReviewRating.GOOD -> BreakColors.actionGood.copy(alpha = 0.12f)
    ReviewRating.EASY -> BreakColors.actionEasy.copy(alpha = 0.12f)
}
