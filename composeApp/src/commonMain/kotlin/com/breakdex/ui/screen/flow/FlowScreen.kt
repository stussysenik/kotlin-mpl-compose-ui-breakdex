package com.breakdex.ui.screen.flow

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.data.BreakdexRepository
import com.breakdex.design.*
import com.breakdex.domain.model.*
import com.breakdex.ui.component.*
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowScreen(
    onBack: () -> Unit = {},
    onMoveClick: (String) -> Unit = {}
) {
    val repository = koinInject<BreakdexRepository>()
    val colorScheme = MaterialTheme.colorScheme

    val allMoves by repository.getAllMoves().collectAsState(initial = emptyList())
    val links by repository.aura.getAllLinks().collectAsState(initial = emptyList())
    val presets by repository.aura.getAllPresets().collectAsState(initial = emptyList())
    var selectedMoveId by remember { mutableStateOf<String?>(null) }
    var selectedPresetId by remember { mutableStateOf<String?>(null) }

    val graphData = remember(allMoves, links, selectedMoveId) {
        if (selectedMoveId != null) {
            val connectedIds = links
                .filter { it.fromMoveId == selectedMoveId || it.toMoveId == selectedMoveId }
                .flatMap { listOf(it.fromMoveId, it.toMoveId) }
                .distinct()
            val nodes = allMoves
                .filter { it.id in connectedIds || it.id == selectedMoveId }
                .map { m ->
                    FlowGraphNode(
                        moveId = m.id, moveName = m.name,
                        learningState = m.learningState.dbValue,
                        category = m.category,
                        affinity = links.find { l ->
                            (l.fromMoveId == selectedMoveId && l.toMoveId == m.id) ||
                            (l.toMoveId == selectedMoveId && l.fromMoveId == m.id)
                        }?.affinity?.displayText,
                        edgeCount = links.count { it.fromMoveId == m.id || it.toMoveId == m.id }
                    )
                }
            FlowGraphData(nodes = nodes, links = links.filter { l ->
                l.fromMoveId == selectedMoveId || l.toMoveId == selectedMoveId
            }, centerMoveId = selectedMoveId)
        } else {
            val nodes = allMoves
                .filter { m -> links.any { it.fromMoveId == m.id || it.toMoveId == m.id } }
                .map { m ->
                    FlowGraphNode(
                        moveId = m.id, moveName = m.name,
                        learningState = m.learningState.dbValue,
                        category = m.category,
                        edgeCount = links.count { it.fromMoveId == m.id || it.toMoveId == m.id }
                    )
                }
            FlowGraphData(nodes = nodes, links = links)
        }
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, "Back") }
                    Text(
                        "Flow",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onBackground
                        )
                    )
                }
                if (selectedMoveId != null) {
                    TextButton(onClick = { selectedMoveId = null }) {
                        Text("Clear focus")
                    }
                }
            }
        }

        if (links.isEmpty()) {
            item {
                EmptyState(
                    icon = { Icon(Icons.Rounded.Hub, null, modifier = Modifier.size(48.dp), tint = colorScheme.onSurfaceVariant.copy(alpha = 0.3f)) },
                    title = "No aura links yet",
                    subtitle = "Connect moves to build your flow graph"
                )
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(BreakRadius.lg.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(BreakSpacing.lg.dp)
                    ) {
                        Text(
                            if (selectedMoveId != null) "Focus Graph" else "Flow Graph",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(BreakSpacing.md.dp))
                        GraphCanvas(
                            graphData = graphData,
                            onNodeClick = { moveId ->
                                selectedMoveId = if (selectedMoveId == moveId) null else moveId
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Connected Moves",
                action = {
                    Text(
                        "${graphData.nodes.size} moves",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            )
        }

        if (graphData.nodes.isEmpty()) {
            item {
                Text(
                    "Select a node or create aura links to see connections",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        } else {
            items(graphData.nodes) { node ->
                Surface(
                    onClick = { onMoveClick(node.moveId) },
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
                                node.moveName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(BreakSpacing.xs.dp)) {
                                StatePill(state = LearningState.fromString(node.learningState))
                                if (node.affinity != null) {
                                    Text(
                                        node.affinity,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (node.edgeCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(BreakRadius.sm.dp),
                                color = colorScheme.primaryContainer
                            ) {
                                Text(
                                    "${node.edgeCount} links",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(BreakSpacing.md.dp)) }
    }
}

@Composable
private fun GraphCanvas(
    graphData: FlowGraphData,
    onNodeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val nodes = graphData.nodes
    val links = graphData.links
    val centerId = graphData.centerMoveId

    if (nodes.isEmpty()) return

    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(size.width, size.height) / 2 - 32.dp.toPx()

        val positions = nodes.mapIndexed { i, node ->
            val angle = (2 * kotlin.math.PI * i / nodes.size).toFloat()
            val x = centerX + radius * kotlin.math.cos(angle.toDouble()).toFloat()
            val y = centerY + radius * kotlin.math.sin(angle.toDouble()).toFloat()
            node.moveId to Offset(x, y)
        }.toMap()

        links.forEach { link ->
            val from = positions[link.fromMoveId] ?: return@forEach
            val to = positions[link.toMoveId] ?: return@forEach
            val affinityColor = when (link.affinity) {
                AuraAffinity.NATURAL -> androidx.compose.ui.graphics.Color(0xFF2D9F78)
                AuraAffinity.POSSIBLE -> androidx.compose.ui.graphics.Color(0xFF4B8BFF)
                AuraAffinity.STRETCH -> androidx.compose.ui.graphics.Color(0xFFC4841D)
            }
            drawLine(
                color = affinityColor.copy(alpha = 0.4f),
                start = from,
                end = to,
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
