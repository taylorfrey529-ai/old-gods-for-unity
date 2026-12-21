package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.RitualCheckResult
import com.example.core.ValidationSeverity
import com.example.ui.theme.AbyssalCrimson
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.CelestialBrass
import com.example.ui.theme.channelColor
import com.example.viewmodel.GraphNodeSnapshot
import com.example.viewmodel.OldGodsUiState
import com.example.viewmodel.RitualUiItem
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RitualsGraphScreen(
    state: OldGodsUiState,
    onExecuteRitual: (String) -> Unit,
    onAddNode: () -> Unit,
    onStepGraph: () -> Unit,
    onValidateGraph: () -> Unit,
    onToggleInvalidEdge: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    val segments = listOf("Rituals", "Resonance Graph")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                segments.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedSegment == index,
                        onClick = { selectedSegment = index },
                        shape = SegmentedButtonDefaults.itemShape(index, segments.size),
                        modifier = Modifier.testTag("ritual_graph_segment_$index")
                    ) {
                        Text(label)
                    }
                }
            }
        }

        if (selectedSegment == 0) {
            item {
                SectionHeader(
                    title = "Ritual Service",
                    subtitle = "Deterministic FNV-1a seeded rolls against SimulationWorld"
                )
            }

            state.lastRitualResult?.let { last ->
                item {
                    val accent = if (last.succeeded) AstralTeal else AbyssalCrimson
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (last.succeeded) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = accent
                            )
                            Column {
                                Text(
                                    text = "${last.ritualName}: ${if (last.succeeded) "Succeeded" else "Failed"}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent
                                )
                                Text(
                                    text = "Deterministic FNV-1a Roll: ${"%.4f".format(last.roll)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(state.rituals, key = { it.definition.id }) { item ->
                RitualCard(
                    item = item,
                    onExecute = { onExecuteRitual(item.definition.id) }
                )
            }
        } else {
            item {
                SectionHeader(
                    title = "OldGodGraphAsset & Validator",
                    subtitle = "Directed weighted resonance graph with real-time validation"
                )
            }

            item {
                GraphCanvasCard(
                    nodes = state.graphNodes,
                    edges = state.graphEdges
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onStepGraph,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("step_graph_button")
                    ) {
                        Icon(Icons.Default.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_step_graph), maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onAddNode,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_graph_node_button")
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_add_node), maxLines = 1)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onValidateGraph,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("validate_graph_button")
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_validate_graph), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onToggleInvalidEdge,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_broken_edge_button")
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.graphHasInvalidEdge) "Repair Edge" else "Test Fault", maxLines = 1)
                    }
                }
            }

            item {
                ValidationReportCard(state = state)
            }

            items(state.graphNodes, key = { it.data.id }) { snapshot ->
                GraphNodeRow(snapshot)
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun RitualCard(item: RitualUiItem, onExecute: () -> Unit) {
    val def = item.definition
    val isReady = item.checkResult is RitualCheckResult.Ready
    val blockedReason = (item.checkResult as? RitualCheckResult.Blocked)?.reason

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = def.displayName, style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (def.oneTimeOnly) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = if (item.isCompleted) "COMPLETED" else "ONE-TIME",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${(def.baseSuccessChance * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = def.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Cost: " + def.costs.joinToString(", ") { "${it.amount.toInt()} ${it.channel.label}" },
                style = MaterialTheme.typography.labelMedium,
                color = AmberWarning
            )
            Text(
                text = "Success: " + def.successChanges.joinToString(", ") {
                    val sign = if (it.amount >= 0f) "+" else ""
                    "$sign${it.amount.toInt()} ${it.channel.label}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = AstralTeal
            )

            if (blockedReason != null) {
                Text(
                    text = blockedReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = AbyssalCrimson
                )
            }

            Button(
                onClick = onExecute,
                enabled = isReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("execute_${def.id}")
            ) {
                Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_execute_ritual))
            }
        }
    }
}

@Composable
private fun GraphCanvasCard(
    nodes: List<GraphNodeSnapshot>,
    edges: List<com.example.core.GraphEdgeData>
) {
    val nodePositions = nodes.associateBy { it.data.id }
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .padding(12.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 28.dp.toPx()
                val usableW = size.width - pad * 2f
                val usableH = size.height - pad * 2f

                fun toOffset(x: Float, y: Float) = Offset(
                    x = pad + x.coerceIn(0f, 1f) * usableW,
                    y = pad + y.coerceIn(0f, 1f) * usableH
                )

                // Draw directed edges
                edges.forEach { edge ->
                    val src = nodePositions[edge.sourceNodeId]
                    val dst = nodePositions[edge.targetNodeId]
                    val edgeColor = channelColor(edge.channel)
                    if (src != null && dst != null) {
                        val start = toOffset(src.data.position.x, src.data.position.y)
                        val end = toOffset(dst.data.position.x, dst.data.position.y)
                        drawLine(
                            color = edgeColor.copy(alpha = 0.65f),
                            start = start,
                            end = end,
                            strokeWidth = 2.dp.toPx()
                        )
                        val angle = atan2(end.y - start.y, end.x - start.x)
                        val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                        val arrowLen = 8.dp.toPx()
                        drawLine(
                            color = edgeColor,
                            start = mid,
                            end = Offset(
                                mid.x - arrowLen * cos(angle - 0.5f),
                                mid.y - arrowLen * sin(angle - 0.5f)
                            ),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawLine(
                            color = edgeColor,
                            start = mid,
                            end = Offset(
                                mid.x - arrowLen * cos(angle + 0.5f),
                                mid.y - arrowLen * sin(angle + 0.5f)
                            ),
                            strokeWidth = 2.dp.toPx()
                        )
                    } else if (src != null) {
                        // Draw broken edge indicator in crimson
                        val start = toOffset(src.data.position.x, src.data.position.y)
                        val brokenEnd = Offset(size.width - pad, pad)
                        drawLine(
                            color = AbyssalCrimson,
                            start = start,
                            end = brokenEnd,
                            strokeWidth = 2.5.dp.toPx()
                        )
                        drawCircle(
                            color = AbyssalCrimson,
                            radius = 6.dp.toPx(),
                            center = brokenEnd,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // Draw nodes
                nodes.forEach { node ->
                    val center = toOffset(node.data.position.x, node.data.position.y)
                    val accent = channelColor(node.dominantChannel)
                    val ringRadius = (12f + node.magnitude * 12f).dp.toPx()
                    drawCircle(
                        color = accent.copy(alpha = 0.22f),
                        radius = ringRadius,
                        center = center
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 10.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = 13.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun ValidationReportCard(state: OldGodsUiState) {
    val issues = state.validationIssues
    val isHealthy = issues.none { it.severity == ValidationSeverity.Error }
    val color = if (isHealthy) AstralTeal else AbyssalCrimson

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f)),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (issues.isEmpty()) "GraphValidator: PASS (0 issues)" else "GraphValidator: ${issues.size} issue(s)",
                style = MaterialTheme.typography.titleSmall,
                color = color
            )
            issues.forEach { issue ->
                val issueColor = when (issue.severity) {
                    ValidationSeverity.Error -> AbyssalCrimson
                    ValidationSeverity.Warning -> AmberWarning
                    ValidationSeverity.Info -> AstralTeal
                }
                Text(
                    text = issue.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = issueColor
                )
            }
        }
    }
}

@Composable
private fun GraphNodeRow(snapshot: GraphNodeSnapshot) {
    val accent = channelColor(snapshot.dominantChannel)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = snapshot.data.displayName, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${snapshot.data.kind.name}  •  ${snapshot.data.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${snapshot.dominantChannel.label} ${"%.1f".format(snapshot.dominantValue)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Text(
                    text = "Mag ${(snapshot.magnitude * 100f).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = CelestialBrass
                )
            }
        }
    }
}
