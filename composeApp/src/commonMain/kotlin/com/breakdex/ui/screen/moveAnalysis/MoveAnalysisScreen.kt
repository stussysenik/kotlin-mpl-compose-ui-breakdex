package com.breakdex.ui.screen.moveAnalysis

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.*
import com.breakdex.ui.component.*

@Composable
fun MoveAnalysisScreen(
    moveId: String,
    onBack: () -> Unit = {}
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                Text(
                    "Analysis",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                shape = RoundedCornerShape(BreakRadius.lg.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Scene3DView(modifier = Modifier.fillMaxSize())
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
                    Text("Pose Markers", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Pose detection requires platform integration (Vision framework on iOS, ML Kit on Android).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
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
                    Text("Review History", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "This feature will show a timeline of all reviews with performance trends.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
