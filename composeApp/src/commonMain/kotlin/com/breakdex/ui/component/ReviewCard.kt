package com.breakdex.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.design.*
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.ReviewCardDisplaySettings
import com.breakdex.domain.model.ReviewRating
import com.breakdex.domain.model.ReviewableItem
import com.breakdex.domain.model.ReviewableItemWithCard

enum class ReviewStage { INFO, CARD_ONLY, ASSESS }

@Composable
fun ReviewCard(
    item: ReviewableItem,
    card: ReviewableItemWithCard?,
    stage: ReviewStage,
    settings: ReviewCardDisplaySettings = ReviewCardDisplaySettings(),
    intervals: Map<ReviewRating, String> = emptyMap(),
    onRate: (ReviewRating) -> Unit = {},
    onToggleStage: (ReviewStage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakRadius.lg.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(BreakSpacing.lg.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (settings.showTitle) {
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    if (settings.showCategory && item.category != null) {
                        Spacer(Modifier.height(BreakSpacing.xxs.dp))
                        val cat = item.category
                        if (cat != null) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (settings.showState && card != null) {
                    StatePill(state = card.learningState)
                }
            }

            Spacer(Modifier.height(BreakSpacing.md.dp))

            VideoPlaceholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                videoPath = item.videoPath,
                playRate = settings.playRate,
                loopEnabled = settings.loopEnabled
            )

            Spacer(Modifier.height(BreakSpacing.md.dp))

            AnimatedVisibility(
                visible = stage == ReviewStage.ASSESS,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                RatingButtonRow(onRate = onRate, intervals = intervals)
            }

            if (card != null) {
                Spacer(Modifier.height(BreakSpacing.sm.dp))
                FsrsInfoBar(card = card, settings = settings)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ReviewStage.entries.forEach { s ->
                    val label = when (s) {
                        ReviewStage.INFO -> "Info"
                        ReviewStage.CARD_ONLY -> "Card"
                        ReviewStage.ASSESS -> "Rate"
                    }
                    TextButton(onClick = { onToggleStage(s) }) {
                        Text(
                            text = label,
                            fontWeight = if (stage == s) FontWeight.Bold else FontWeight.Normal,
                            color = if (stage == s) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoPlaceholder(
    videoPath: String?,
    playRate: Float = 1f,
    loopEnabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(BreakRadius.md.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (videoPath != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play video",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(BreakSpacing.xs.dp))
                    Text(
                        text = "Video ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            } else {
                Text(
                    text = "No video",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }

            if (playRate != 1f || loopEnabled) {
                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(BreakSpacing.xs.dp),
                    horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xxs.dp)
                ) {
                    if (playRate != 1f) {
                        Surface(
                            shape = RoundedCornerShape(BreakRadius.sm.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${playRate}x",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (loopEnabled) {
                        Surface(
                            shape = RoundedCornerShape(BreakRadius.sm.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Loop",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FsrsInfoBar(
    card: ReviewableItemWithCard,
    settings: ReviewCardDisplaySettings,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
    ) {
        FsrsInfoChip(label = "State", value = card.stateLabel)
        if (settings.showDifficulty) {
            FsrsInfoChip(
                label = "Difficulty",
                value = "${(card.card?.difficulty?.times(100))?.toInt() ?: 0}%"
            )
        }
        if (settings.showRetrievability) {
            FsrsInfoChip(
                label = "Memory",
                value = "${(card.retrievability * 100).toInt()}%"
            )
        }
    }
}

@Composable
fun FsrsInfoChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
