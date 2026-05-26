package com.breakdex.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakColors
import com.breakdex.design.BreakRadius
import com.breakdex.design.BreakSpacing

data class ComboStep(
    val index: Int,
    val moveName: String,
    val learningState: String,
    val isActive: Boolean = false
)

data class TimelineEvent(
    val title: String,
    val subtitle: String? = null,
    val isFirst: Boolean = false,
    val isLast: Boolean = false,
    val isActive: Boolean = false
)

@Composable
fun ComboStepLine(
    steps: List<ComboStep>,
    currentStepIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        steps.forEachIndexed { i, step ->
            val isCurrent = i == currentStepIndex
            val isPast = i < currentStepIndex
            ComboStepRow(
                step = step,
                isFirst = i == 0,
                isLast = i == steps.lastIndex,
                isActive = isCurrent,
                isComplete = isPast
            )
        }
    }
}

@Composable
private fun ComboStepRow(
    step: ComboStep,
    isFirst: Boolean,
    isLast: Boolean,
    isActive: Boolean,
    isComplete: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BreakSpacing.md.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp)
        ) {
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(
                            if (isComplete) BreakColors.success
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }

            Box(
                modifier = Modifier
                    .size(if (isActive) 28.dp else 20.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isComplete -> BreakColors.success
                            isActive -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${step.index}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isComplete || isActive)
                            MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(
                            if (isComplete) BreakColors.success
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        Spacer(Modifier.width(BreakSpacing.sm.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.moveName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            StatePill(
                state = com.breakdex.domain.model.LearningState.fromString(step.learningState)
            )
        }
    }
}

@Composable
fun TimelineNode(
    event: TimelineEvent,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BreakSpacing.md.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            if (!event.isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(12.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        if (event.isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline
                    )
            )

            if (!event.isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(12.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
            }
        }

        Spacer(Modifier.width(BreakSpacing.sm.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (event.isActive) FontWeight.SemiBold else FontWeight.Normal
                )
            )
            if (event.subtitle != null) {
                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
