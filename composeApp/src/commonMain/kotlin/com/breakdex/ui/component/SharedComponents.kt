package com.breakdex.ui.component

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.design.*
import com.breakdex.domain.model.ReviewRating
import kotlin.math.roundToInt

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: ButtonVariant = ButtonVariant.PRIMARY
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(BreakRadius.md.dp),
        colors = buttonColors(variant),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(BreakRadius.md.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun GhostButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(BreakRadius.md.dp),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun RatingButtonRow(
    onRate: (ReviewRating) -> Unit,
    modifier: Modifier = Modifier,
    intervals: Map<ReviewRating, String>? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
    ) {
        ReviewRating.entries.forEach { rating ->
            RatingButton(
                rating = rating,
                interval = intervals?.get(rating),
                onClick = { onRate(rating) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RatingButton(
    rating: ReviewRating,
    interval: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = ratingColor(rating)
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(BreakRadius.sm.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.12f),
            contentColor = color
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                rating.displayText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
            if (interval != null) {
                Text(
                    interval,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = color.copy(alpha = 0.7f)
                    )
                )
            }
        }
    }
}

@Composable
fun StatePill(
    state: com.breakdex.domain.model.LearningState,
    modifier: Modifier = Modifier
) {
    val pillVariant = when (state) {
        com.breakdex.domain.model.LearningState.NEW -> StatePillVariant.NEW
        com.breakdex.domain.model.LearningState.LEARNING -> StatePillVariant.LEARNING
        com.breakdex.domain.model.LearningState.MASTERY -> StatePillVariant.MASTERY
    }
    val color = statePillColor(pillVariant)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(BreakRadius.sm.dp),
        color = color.copy(alpha = 0.10f)
    ) {
        Text(
            state.displayText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = BreakSpacing.lg.dp, bottom = BreakSpacing.sm.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        )
        action?.invoke()
    }
}

@Composable
fun EmptyState(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BreakSpacing.xxl.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(Modifier.height(BreakSpacing.md.dp))
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        )
        if (subtitle != null) {
            Spacer(Modifier.height(BreakSpacing.xs.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            )
        }
        action?.let {
            Spacer(Modifier.height(BreakSpacing.lg.dp))
            it()
        }
    }
}

@Composable
fun formatInterval(days: Double): String = when {
    days < 1.0 / 24.0 -> "<1m"
    days < 1.0 / 6.0 -> "${(days * 24 * 60).toInt()}m"
    days < 1.0 -> "${(days * 24).toInt()}h"
    days < 30.0 -> "${days.toInt()}d"
    days < 365.0 -> "${(days / 3.0).roundToInt() / 10.0}mo"
    else -> "${(days / 36.5).roundToInt() / 10.0}y"
}
