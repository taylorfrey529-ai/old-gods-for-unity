package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.anthology.FictionalNpcDirective
import com.example.anthology.WhisperingDeepController
import com.example.ui.theme.AbyssalCrimson
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AstralTeal
import com.example.ui.theme.CelestialBrass
import com.example.ui.theme.RiftViolet
import com.example.viewmodel.AbilityUiItem
import com.example.viewmodel.ArchetypeTab
import com.example.viewmodel.BlackArchiveUiState
import com.example.viewmodel.DreamingPrisonUiState
import com.example.viewmodel.EndlessHungerUiState
import com.example.viewmodel.LivingHeartUiState
import com.example.viewmodel.OldGodsUiState
import com.example.viewmodel.WhisperingDeepUiState
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ArchetypesScreen(
    state: OldGodsUiState,
    onSelectArchetype: (ArchetypeTab) -> Unit,
    onToggleContainment: (ArchetypeTab) -> Unit,
    onPurgeLivingHeart: () -> Unit,
    onFeedEndlessHunger: () -> Unit,
    onRegisterDreamer: () -> Unit,
    onSootheDreamers: () -> Unit,
    onStabilizeBlackArchive: () -> Unit,
    onAdjustNpcPressure: (String, Float) -> Unit,
    onTriggerAbility: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Cosmic Archetypes",
                subtitle = "Five Anthology controllers with live containment locks"
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArchetypeTab.entries.forEach { tab ->
                    val isSelected = tab == state.selectedArchetype
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectArchetype(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("archetype_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        item {
            when (state.selectedArchetype) {
                ArchetypeTab.LivingHeart -> LivingHeartPanel(
                    ui = state.livingHeart,
                    onToggleContainment = { onToggleContainment(ArchetypeTab.LivingHeart) },
                    onPurge = onPurgeLivingHeart
                )
                ArchetypeTab.EndlessHunger -> EndlessHungerPanel(
                    ui = state.endlessHunger,
                    onToggleContainment = { onToggleContainment(ArchetypeTab.EndlessHunger) },
                    onFeed = onFeedEndlessHunger
                )
                ArchetypeTab.DreamingPrison -> DreamingPrisonPanel(
                    ui = state.dreamingPrison,
                    onToggleContainment = { onToggleContainment(ArchetypeTab.DreamingPrison) },
                    onRegisterDreamer = onRegisterDreamer,
                    onSoothe = onSootheDreamers
                )
                ArchetypeTab.BlackArchive -> BlackArchivePanel(
                    ui = state.blackArchive,
                    onToggleContainment = { onToggleContainment(ArchetypeTab.BlackArchive) },
                    onStabilize = onStabilizeBlackArchive
                )
                ArchetypeTab.WhisperingDeep -> WhisperingDeepPanel(
                    ui = state.whisperingDeep,
                    onToggleContainment = { onToggleContainment(ArchetypeTab.WhisperingDeep) },
                    onAdjustPressure = onAdjustNpcPressure
                )
            }
        }

        item {
            SectionHeader(
                title = "Anthology Abilities",
                subtitle = "Data-driven AbilityRuntime with live cooldown timers"
            )
        }

        items(state.abilities.size) { index ->
            AbilityCard(
                item = state.abilities[index],
                onCast = { onTriggerAbility(state.abilities[index].definition.id) }
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ContainmentRow(
    title: String,
    badgeText: String,
    badgeColor: Color,
    contained: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = badgeColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f))
            ) {
                Text(
                    text = badgeText.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (contained) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = if (contained) "Contained" else "Active",
                tint = if (contained) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Switch(
                checked = contained,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("containment_switch")
            )
        }
    }
}

@Composable
private fun LivingHeartPanel(
    ui: LivingHeartUiState,
    onToggleContainment: () -> Unit,
    onPurge: () -> Unit
) {
    val pulse = (sin(ui.pulsePhase) * 0.5f + 0.5f).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ContainmentRow(
                title = "Living Heart",
                badgeText = ui.state.label,
                badgeColor = AbyssalCrimson,
                contained = ui.contained,
                onToggle = onToggleContainment
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = min(size.width, size.height) * 0.42f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AbyssalCrimson.copy(alpha = 0.25f + ui.corruption * 0.35f * pulse),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxR * (0.8f + pulse * 0.25f)
                        ),
                        radius = maxR,
                        center = center
                    )

                    drawCircle(
                        color = AbyssalCrimson.copy(alpha = 0.4f),
                        radius = maxR * 0.85f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    ui.growths.forEach { node ->
                        val gx = center.x + cos(node.angleRad) * maxR * node.radiusFraction
                        val gy = center.y + sin(node.angleRad) * maxR * node.radiusFraction
                        drawLine(
                            color = AbyssalCrimson.copy(alpha = 0.32f),
                            start = center,
                            end = Offset(gx, gy),
                            strokeWidth = 1.5.dp.toPx()
                        )
                        drawCircle(
                            color = AbyssalCrimson,
                            radius = (4f * node.scale).dp.toPx(),
                            center = Offset(gx, gy)
                        )
                    }

                    drawCircle(
                        color = AbyssalCrimson,
                        radius = (14f + pulse * 6f * ui.corruption).dp.toPx(),
                        center = center
                    )
                }
            }

            MetricBar(
                label = "Corruption",
                valueText = "${(ui.corruption * 100f).toInt()}%",
                progress = ui.corruption,
                color = AbyssalCrimson
            )
            MetricBar(
                label = "Organic Growths",
                valueText = "${ui.growths.size} / 25",
                progress = ui.growths.size / 25f,
                color = CelestialBrass
            )

            FilledTonalButton(
                onClick = onPurge,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("purge_living_heart_button")
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Purge Organic Corruption (-25%)")
            }
        }
    }
}

@Composable
private fun EndlessHungerPanel(
    ui: EndlessHungerUiState,
    onToggleContainment: () -> Unit,
    onFeed: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ContainmentRow(
                title = "Endless Hunger",
                badgeText = "Phase: ${ui.phase.label}",
                badgeColor = AmberWarning,
                contained = ui.contained,
                onToggle = onToggleContainment
            )
            Text(
                text = "Escalates through Sealed -> Stirring -> Devouring -> Unbound while feeding Spawn and Corruption channels.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MetricBar(
                label = "Hunger (Spawn Channel)",
                valueText = "${"%.1f".format(ui.hunger)} / 100",
                progress = ui.hunger / 100f,
                color = AmberWarning
            )
            MetricBar(
                label = "Rage (Corruption Channel)",
                valueText = "${"%.1f".format(ui.rage)} / 100",
                progress = ui.rage / 100f,
                color = AbyssalCrimson
            )
            Button(
                onClick = onFeed,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_hunger_button")
            ) {
                Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_feed_hunger))
            }
        }
    }
}

@Composable
private fun DreamingPrisonPanel(
    ui: DreamingPrisonUiState,
    onToggleContainment: () -> Unit,
    onRegisterDreamer: () -> Unit,
    onSoothe: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ContainmentRow(
                title = "Dreaming Prison",
                badgeText = "Nightmare ${ui.worldNightmare.toInt()} / 1000",
                badgeColor = RiftViolet,
                contained = ui.contained,
                onToggle = onToggleContainment
            )
            MetricBar(
                label = "World Nightmare",
                valueText = "${"%.1f".format(ui.worldNightmare)}",
                progress = ui.worldNightmare / 1000f,
                color = RiftViolet
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onRegisterDreamer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("register_dreamer_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_register_dreamer), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSoothe,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("soothe_dreamers_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Soothe", maxLines = 1)
                }
            }

            ui.dreamers.forEach { dreamer ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = dreamer.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (dreamer.isOverwhelmed) "OVERWHELMED" else "RES ${dreamer.resistance.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (dreamer.isOverwhelmed) AbyssalCrimson else AstralTeal
                            )
                        }
                        MetricBar(
                            label = "Clarity",
                            valueText = "${dreamer.clarity.toInt()}%",
                            progress = dreamer.clarity / 100f,
                            color = AstralTeal
                        )
                        MetricBar(
                            label = "Nightmare",
                            valueText = "${dreamer.nightmare.toInt()}%",
                            progress = dreamer.nightmare / 100f,
                            color = RiftViolet
                        )
                    }
                }
            }

            if (ui.recentWhispers.isNotEmpty()) {
                Text(text = "Recent Whispers", style = MaterialTheme.typography.titleSmall)
                ui.recentWhispers.take(4).forEach { whisper ->
                    Text(
                        text = "${whisper.dreamerName}: \"${whisper.message}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BlackArchivePanel(
    ui: BlackArchiveUiState,
    onToggleContainment: () -> Unit,
    onStabilize: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ContainmentRow(
                title = "Black Archive",
                badgeText = "Generation ${ui.generation}",
                badgeColor = AstralTeal,
                contained = ui.contained,
                onToggle = onToggleContainment
            )

            ui.lastContainmentReason?.let { reason ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = AbyssalCrimson.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AbyssalCrimson)
                ) {
                    Text(
                        text = "Auto-Containment Triggered: $reason",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AbyssalCrimson,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            ui.entities.forEach { entity ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(entity.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = entity.affinity.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = CelestialBrass
                            )
                        }
                        MetricBar(
                            label = "Intelligence",
                            valueText = "${(entity.intelligence * 100f).toInt()}%",
                            progress = entity.intelligence,
                            color = AstralTeal
                        )
                        MetricBar(
                            label = "Stability (Containment <= 15%)",
                            valueText = "${(entity.stability * 100f).toInt()}%",
                            progress = entity.stability,
                            color = if (entity.stability < 0.3f) AbyssalCrimson else CelestialBrass
                        )
                        entity.memories.lastOrNull()?.let { latest ->
                            Text(
                                text = latest,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = onStabilize,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stabilize_archive_button")
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Stabilize Archive Entities (+25%)")
            }
        }
    }
}

@Composable
private fun WhisperingDeepPanel(
    ui: WhisperingDeepUiState,
    onToggleContainment: () -> Unit,
    onAdjustPressure: (String, Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ContainmentRow(
                title = "Whispering Deep",
                badgeText = "NPC Directive Matrix",
                badgeColor = RiftViolet,
                contained = ui.contained,
                onToggle = onToggleContainment
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.fictional_npc_disclaimer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            ui.npcs.forEach { npc ->
                val collapse = WhisperingDeepController.predictCollapseProbability(npc)
                val directiveColor = when (npc.directive) {
                    FictionalNpcDirective.Isolate -> AbyssalCrimson
                    FictionalNpcDirective.Stabilize -> AmberWarning
                    else -> AstralTeal
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(npc.id, style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = directiveColor.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = npc.directive.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = directiveColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        MetricBar(
                            label = "Predicted Collapse Probability",
                            valueText = "${(collapse * 100f).toInt()}%",
                            progress = collapse,
                            color = directiveColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Recursive Pressure",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(npc.recursivePressure * 100f).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = npc.recursivePressure,
                            onValueChange = { onAdjustPressure(npc.id, it) },
                            valueRange = 0f..1f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AbilityCard(item: AbilityUiItem, onCast: () -> Unit) {
    val def = item.definition
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = def.displayName, style = MaterialTheme.typography.titleMedium)
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = def.delivery.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = def.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = def.effects.joinToString("  •  ") { "+${it.amount.toInt()} ${it.channel.label}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Button(
                onClick = onCast,
                enabled = item.isReady,
                modifier = Modifier.testTag("cast_${def.id}")
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (item.isReady) "Cast" else "${"%.1f".format(item.remainingCooldown)}s")
            }
        }
    }
}

@Composable
fun MetricBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}
