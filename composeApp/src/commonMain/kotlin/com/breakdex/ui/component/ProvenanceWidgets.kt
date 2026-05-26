package com.breakdex.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakRadius
import com.breakdex.design.BreakSpacing
import com.breakdex.domain.model.ProvenanceEvent
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun ProvenanceTrailWidget(
    events: List<ProvenanceEvent>,
    modifier: Modifier = Modifier
) {
    if (events.isEmpty()) {
        Text(
            text = "No history available",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = modifier.padding(BreakSpacing.md.dp)
        )
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
    ) {
        SectionHeader(title = "History")

        events.take(20).forEach { event ->
            ProvenanceEventRow(event = event)
        }
    }
}

@Composable
fun ProvenanceEventRow(
    event: ProvenanceEvent,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BreakSpacing.md.dp, vertical = BreakSpacing.xxs.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatEventLabel(event.eventType),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = formatTimestamp(event.timestamp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }

        SourceOriginBadge(source = event.entityType)
    }
}

@Composable
fun SourceOriginBadge(
    source: String,
    modifier: Modifier = Modifier
) {
    val label = when (source.lowercase()) {
        "move" -> "Move"
        "combo" -> "Combo"
        "deck" -> "Deck"
        "lab" -> "Lab"
        "review" -> "Review"
        "sync" -> "Sync"
        else -> source.replaceFirstChar { it.uppercase() }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(BreakRadius.sm.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatEventLabel(eventType: String): String = when (eventType.lowercase()) {
    "created" -> "Created"
    "updated" -> "Updated"
    "deleted" -> "Deleted"
    "archived" -> "Archived"
    "restored" -> "Restored"
    "reviewed" -> "Reviewed"
    "synced" -> "Synced"
    "imported" -> "Imported"
    "exported" -> "Exported"
    else -> eventType.replaceFirstChar { it.uppercase() }
}

private fun formatTimestamp(instant: Instant): String {
    val dt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val now = kotlinx.datetime.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val yesterday = dt.date.dayOfYear == now.date.dayOfYear - 1 && dt.date.year == now.date.year
    return when {
        dt.date == now.date -> "Today ${dt.hour.toString().padStart(2, '0')}:${dt.minute.toString().padStart(2, '0')}"
        yesterday -> "Yesterday"
        else -> "${dt.monthNumber}/${dt.dayOfMonth}/${dt.year}"
    }
}
