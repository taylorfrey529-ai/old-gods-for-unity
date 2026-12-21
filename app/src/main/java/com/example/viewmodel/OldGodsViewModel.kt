package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.anthology.AbilityDefinition
import com.example.anthology.AbilityRuntime
import com.example.anthology.AnthologyCatalog
import com.example.anthology.ArchiveEntity
import com.example.anthology.BlackArchiveController
import com.example.anthology.DreamerState
import com.example.anthology.DreamingPrisonController
import com.example.anthology.EndlessHungerController
import com.example.anthology.FictionalNpcState
import com.example.anthology.GrowthState
import com.example.anthology.HungerPhase
import com.example.anthology.LivingHeartController
import com.example.anthology.OrganicGrowthNode
import com.example.anthology.WhisperEvent
import com.example.anthology.WhisperingDeepController
import com.example.core.CultState
import com.example.core.DeterministicScheduler
import com.example.core.DiagnosticEntry
import com.example.core.DiagnosticLevel
import com.example.core.DiagnosticsService
import com.example.core.EventBus
import com.example.core.GraphEdgeData
import com.example.core.GraphNodeData
import com.example.core.GraphNodeKind
import com.example.core.GraphPosition
import com.example.core.GraphValidator
import com.example.core.JournalEntry
import com.example.core.OldGodGraphAsset
import com.example.core.PersistenceService
import com.example.core.ResonanceChange
import com.example.core.ResonanceChannel
import com.example.core.ResonanceCost
import com.example.core.ResonanceProfile
import com.example.core.RitualCheckResult
import com.example.core.RitualDefinition
import com.example.core.RitualResolved
import com.example.core.RitualService
import com.example.core.RuntimeGraph
import com.example.core.SimulationService
import com.example.core.SimulationWorld
import com.example.core.StableId
import com.example.core.ThreatTier
import com.example.core.ValidationIssue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

enum class ArchetypeTab(val label: String) {
    LivingHeart("Living Heart"),
    EndlessHunger("Endless Hunger"),
    DreamingPrison("Dreaming Prison"),
    BlackArchive("Black Archive"),
    WhisperingDeep("Whispering Deep")
}

data class LivingHeartUiState(
    val contained: Boolean,
    val corruption: Float,
    val state: GrowthState,
    val pulsePhase: Float,
    val growths: List<OrganicGrowthNode>,
    val resonance: Map<ResonanceChannel, Float>
)

data class EndlessHungerUiState(
    val contained: Boolean,
    val hunger: Float,
    val rage: Float,
    val phase: HungerPhase,
    val resonance: Map<ResonanceChannel, Float>
)

data class DreamingPrisonUiState(
    val contained: Boolean,
    val worldNightmare: Float,
    val dreamers: List<DreamerState>,
    val recentWhispers: List<WhisperEvent>,
    val resonance: Map<ResonanceChannel, Float>
)

data class BlackArchiveUiState(
    val contained: Boolean,
    val generation: Int,
    val entities: List<ArchiveEntity>,
    val lastContainmentReason: String?,
    val resonance: Map<ResonanceChannel, Float>
)

data class WhisperingDeepUiState(
    val contained: Boolean,
    val npcs: List<FictionalNpcState>,
    val resonance: Map<ResonanceChannel, Float>
)

data class AbilityUiItem(
    val definition: AbilityDefinition,
    val remainingCooldown: Float,
    val isReady: Boolean
)

data class RitualUiItem(
    val definition: RitualDefinition,
    val checkResult: RitualCheckResult,
    val isCompleted: Boolean
)

data class GraphNodeSnapshot(
    val data: GraphNodeData,
    val magnitude: Float,
    val dominantChannel: ResonanceChannel,
    val dominantValue: Float
)

data class OldGodsUiState(
    val isRunning: Boolean = false,
    val seed: Int = 42,
    val tick: Long = 0L,
    val elapsedTime: Float = 0f,
    val threat: ThreatTier = ThreatTier.Dormant,
    val normalizedMagnitude: Float = 0f,
    val resonance: Map<ResonanceChannel, Float> = emptyMap(),
    val cults: List<CultState> = emptyList(),
    val hasSavedSnapshot: Boolean = false,
    val snapshotJsonPreview: String? = null,
    val selectedArchetype: ArchetypeTab = ArchetypeTab.LivingHeart,
    val livingHeart: LivingHeartUiState,
    val endlessHunger: EndlessHungerUiState,
    val dreamingPrison: DreamingPrisonUiState,
    val blackArchive: BlackArchiveUiState,
    val whisperingDeep: WhisperingDeepUiState,
    val abilities: List<AbilityUiItem> = emptyList(),
    val rituals: List<RitualUiItem> = emptyList(),
    val lastRitualResult: RitualResolved? = null,
    val graphNodes: List<GraphNodeSnapshot> = emptyList(),
    val graphEdges: List<GraphEdgeData> = emptyList(),
    val validationIssues: List<ValidationIssue> = emptyList(),
    val graphHasInvalidEdge: Boolean = false,
    val diagnostics: List<DiagnosticEntry> = emptyList(),
    val journal: List<JournalEntry> = emptyList(),
    val bannerMessage: String? = null
)

class OldGodsViewModel(application: Application) : AndroidViewModel(application) {

    private val saveFile = File(application.filesDir, "old-gods-save.json")

    // Core services (com.example.core)
    private val scheduler = DeterministicScheduler(fixedStepSeconds = 0.1f)
    private val eventBus = EventBus()
    private val diagnostics = DiagnosticsService(capacity = 256)
    private val persistence = PersistenceService()
    private var world = createInitialWorld()
    private var graphAsset = createInitialGraph()
    private var runtimeGraph: RuntimeGraph? = RuntimeGraph(graphAsset)
    private var simulationService = createSimulationService()
    private var ritualService = createRitualService()

    // Anthology controllers & ability runtime (com.example.anthology)
    private var livingHeart = LivingHeartController()
    private var endlessHunger = EndlessHungerController()
    private var dreamingPrison = DreamingPrisonController()
    private var blackArchive = BlackArchiveController()
    private var whisperingDeep = WhisperingDeepController()
    private val abilityRuntime = AbilityRuntime()

    private val ritualCatalog: List<RitualDefinition> = listOf(
        RitualDefinition(
            id = "ritual-veil-attunement",
            displayName = "Veil Attunement",
            description = "Expends Knowledge to open a stable harmonic corridor into Dream and Gate channels.",
            costs = listOf(ResonanceCost(ResonanceChannel.Knowledge, 12f)),
            successChanges = listOf(
                ResonanceChange(ResonanceChannel.Dream, 18f),
                ResonanceChange(ResonanceChannel.Gate, 15f)
            ),
            baseSuccessChance = 0.85f,
            oneTimeOnly = false
        ),
        RitualDefinition(
            id = "ritual-abyssal-convergence",
            displayName = "Abyssal Convergence",
            description = "Channels Ocean and Void currents to amplify Fate resonance across the graph.",
            costs = listOf(
                ResonanceCost(ResonanceChannel.Ocean, 10f),
                ResonanceCost(ResonanceChannel.Void, 10f)
            ),
            successChanges = listOf(
                ResonanceChange(ResonanceChannel.Fate, 26f),
                ResonanceChange(ResonanceChannel.Time, 14f)
            ),
            baseSuccessChance = 0.72f,
            oneTimeOnly = false
        ),
        RitualDefinition(
            id = "ritual-sealing-covenant",
            displayName = "Sealing Covenant",
            description = "One-time harmonic rite that tempers Madness and Corruption while anchoring Knowledge.",
            costs = listOf(
                ResonanceCost(ResonanceChannel.Knowledge, 20f),
                ResonanceCost(ResonanceChannel.Gate, 10f)
            ),
            successChanges = listOf(
                ResonanceChange(ResonanceChannel.Madness, -18f),
                ResonanceChange(ResonanceChannel.Corruption, -15f),
                ResonanceChange(ResonanceChannel.Time, 22f)
            ),
            baseSuccessChance = 0.80f,
            oneTimeOnly = true
        ),
        RitualDefinition(
            id = "ritual-starless-threshold",
            displayName = "Starless Threshold",
            description = "High-risk invocation drawing deeply on Gate and Fate to summon apocalyptic Void.",
            costs = listOf(
                ResonanceCost(ResonanceChannel.Gate, 18f),
                ResonanceCost(ResonanceChannel.Fate, 15f)
            ),
            successChanges = listOf(
                ResonanceChange(ResonanceChannel.Void, 35f),
                ResonanceChange(ResonanceChannel.Madness, 22f)
            ),
            baseSuccessChance = 0.58f,
            oneTimeOnly = true
        )
    )

    private var simLoopJob: Job? = null
    private var selectedArchetype: ArchetypeTab = ArchetypeTab.LivingHeart
    private var lastRitualResult: RitualResolved? = null
    private var validationIssues: List<ValidationIssue> = emptyList()
    private var snapshotPreview: String? = null
    private var cultCounter = 3
    private var dreamerCounter = 4
    private var nodeCounter = 6

    private val _uiState = MutableStateFlow(buildUiState(isRunning = false, banner = null))
    val uiState: StateFlow<OldGodsUiState> = _uiState.asStateFlow()

    init {
        initializeServices()
        wireArchetypeCallbacks()
        validationIssues = GraphValidator.validate(graphAsset)
        persistence.append(0L, "Bootstrap", "Old Gods Core & Anthology initialized (seed=${world.seed}).")
        refreshState()
    }

    private fun createInitialWorld(): SimulationWorld {
        val resonance = ResonanceProfile().apply {
            set(ResonanceChannel.Knowledge, 24f)
            set(ResonanceChannel.Dream, 16f)
            set(ResonanceChannel.Void, 14f)
            set(ResonanceChannel.Ocean, 12f)
            set(ResonanceChannel.Gate, 10f)
            set(ResonanceChannel.Time, 8f)
        }
        return SimulationWorld(
            seed = 42,
            tick = 0L,
            threat = ThreatTier.Dormant,
            resonance = resonance,
            cults = mutableListOf(
                CultState("cult-observatory", "Order of the Brass Lens", members = 12f, exposure = 0.08f, favoredChannel = ResonanceChannel.Knowledge),
                CultState("cult-tide", "Keepers of the Deep", members = 8f, exposure = 0.05f, favoredChannel = ResonanceChannel.Ocean)
            )
        )
    }

    private fun createInitialGraph(): OldGodGraphAsset {
        val asset = OldGodGraphAsset()
        val entity = asset.addNode(
            GraphNodeKind.Entity,
            "Prime Anchor",
            GraphPosition(0.50f, 0.18f),
            ResonanceProfile().apply { set(ResonanceChannel.Knowledge, 32f); set(ResonanceChannel.Void, 20f) },
            id = "node-anchor"
        )
        val cult = asset.addNode(
            GraphNodeKind.Cult,
            "Brass Lens",
            GraphPosition(0.18f, 0.45f),
            ResonanceProfile().apply { set(ResonanceChannel.Knowledge, 18f) },
            id = "node-cult"
        )
        val relic = asset.addNode(
            GraphNodeKind.Relic,
            "Astrolabe Core",
            GraphPosition(0.82f, 0.45f),
            ResonanceProfile().apply { set(ResonanceChannel.Time, 16f) },
            id = "node-relic"
        )
        val gate = asset.addNode(
            GraphNodeKind.Gate,
            "Outer Threshold",
            GraphPosition(0.32f, 0.80f),
            ResonanceProfile().apply { set(ResonanceChannel.Gate, 12f) },
            id = "node-gate"
        )
        val manifestation = asset.addNode(
            GraphNodeKind.Manifestation,
            "Astral Rift",
            GraphPosition(0.68f, 0.80f),
            ResonanceProfile().apply { set(ResonanceChannel.Dream, 14f) },
            id = "node-rift"
        )

        asset.addEdge(entity.id, cult.id, ResonanceChannel.Knowledge, 0.18f, id = "edge-1")
        asset.addEdge(entity.id, relic.id, ResonanceChannel.Void, 0.15f, id = "edge-2")
        asset.addEdge(cult.id, gate.id, ResonanceChannel.Knowledge, 0.22f, id = "edge-3")
        asset.addEdge(relic.id, manifestation.id, ResonanceChannel.Void, 0.20f, id = "edge-4")
        asset.addEdge(gate.id, manifestation.id, ResonanceChannel.Gate, 0.12f, id = "edge-5")
        return asset
    }

    private fun createSimulationService() = SimulationService(
        world = world,
        scheduler = scheduler,
        eventBus = eventBus,
        diagnostics = diagnostics,
        graphProvider = { runtimeGraph }
    )

    private fun createRitualService() = RitualService(
        world = world,
        eventBus = eventBus,
        diagnostics = diagnostics
    )

    private fun initializeServices() {
        diagnostics.initialize()
        eventBus.initialize()
        scheduler.initialize()
        persistence.initialize()
        simulationService.initialize()
        ritualService.initialize()
    }

    private fun wireArchetypeCallbacks() {
        dreamingPrison.onWhisper = { dreamer, line ->
            diagnostics.record(DiagnosticLevel.Info, "DreamingPrison", "${dreamer.name}: \"$line\"", world.tick)
        }
        blackArchive.onContainmentTriggered = { reason ->
            diagnostics.record(DiagnosticLevel.Warning, "BlackArchive", reason, world.tick)
            persistence.append(world.tick, "Containment", reason)
        }
    }

    fun toggleRunning() {
        if (simLoopJob != null) {
            stopLoop()
            refreshState()
        } else {
            startLoop()
        }
    }

    private fun startLoop() {
        simLoopJob?.cancel()
        simLoopJob = viewModelScope.launch {
            refreshState(isRunning = true)
            while (true) {
                delay(150L)
                advanceSimulation(0.1)
            }
        }
    }

    private fun stopLoop() {
        simLoopJob?.cancel()
        simLoopJob = null
    }

    fun stepTicks(count: Int) {
        if (count <= 0) return
        advanceSimulation(count * scheduler.fixedStepSeconds.toDouble())
    }

    private fun advanceSimulation(seconds: Double) {
        val steps = scheduler.advance(seconds)
        if (steps > 0) {
            val dt = steps * scheduler.fixedStepSeconds
            livingHeart.stepIfActive(dt)
            endlessHunger.stepIfActive(dt)
            dreamingPrison.stepIfActive(dt)
            blackArchive.stepIfActive(dt)
            whisperingDeep.stepIfActive(dt)
            refreshState()
        }
    }

    fun injectResonance(channel: ResonanceChannel, amount: Float = 10f) {
        val updated = world.resonance.add(channel, amount)
        simulationService.recalculateThreat()
        diagnostics.record(
            DiagnosticLevel.Info,
            "Resonance",
            "Injected +${amount.toInt()} ${channel.label} (now ${"%.1f".format(updated)}).",
            world.tick
        )
        persistence.append(world.tick, "InjectResonance", "${channel.label} += $amount")
        refreshState(banner = "${channel.label} resonance +${amount.toInt()}")
    }

    fun foundCult() {
        val names = listOf(
            "Circle of the Hollow Star",
            "Sable Cartographers",
            "Tidebound Choir",
            "Archive Watchers",
            "Threshold Loom"
        )
        val channels = listOf(
            ResonanceChannel.Knowledge,
            ResonanceChannel.Dream,
            ResonanceChannel.Void,
            ResonanceChannel.Ocean,
            ResonanceChannel.Gate
        )
        val index = (cultCounter - 1) % names.size
        val cult = CultState(
            cultId = StableId.newId("cult").value,
            displayName = "${names[index]} #$cultCounter",
            members = 6f,
            exposure = 0.02f,
            favoredChannel = channels[index]
        )
        cultCounter++
        world.cults.add(cult)
        diagnostics.record(DiagnosticLevel.Info, "Cult", "Founded ${cult.displayName} (${cult.favoredChannel.label}).", world.tick)
        persistence.append(world.tick, "CultFounded", cult.displayName)
        refreshState(banner = "Founded ${cult.displayName}")
    }

    fun executeRitual(ritualId: String) {
        val ritual = ritualCatalog.find { it.id == ritualId } ?: return
        when (val check = ritualService.canExecute(ritual)) {
            is RitualCheckResult.Blocked -> {
                refreshState(banner = check.reason)
            }
            RitualCheckResult.Ready -> {
                val result = ritualService.execute(ritual)
                simulationService.recalculateThreat()
                lastRitualResult = result
                persistence.append(
                    world.tick,
                    "RitualResolved",
                    "${ritual.displayName}: ${if (result.succeeded) "SUCCESS" else "FAILED"} (roll=${"%.3f".format(result.roll)})"
                )
                val status = if (result.succeeded) "succeeded" else "failed"
                refreshState(banner = "${ritual.displayName} $status (roll ${"%.2f".format(result.roll)})")
            }
        }
    }

    fun selectArchetype(tab: ArchetypeTab) {
        selectedArchetype = tab
        refreshState()
    }

    fun toggleArchetypeContainment(tab: ArchetypeTab) {
        val controller = when (tab) {
            ArchetypeTab.LivingHeart -> livingHeart
            ArchetypeTab.EndlessHunger -> endlessHunger
            ArchetypeTab.DreamingPrison -> dreamingPrison
            ArchetypeTab.BlackArchive -> blackArchive
            ArchetypeTab.WhisperingDeep -> whisperingDeep
        }
        val next = !controller.contained
        controller.setContained(next)
        diagnostics.record(
            DiagnosticLevel.Info,
            "Containment",
            "${controller.title} containment ${if (next) "ENGAGED" else "RELEASED"}.",
            world.tick
        )
        refreshState(banner = "${controller.title}: ${if (next) "Contained" else "Active"}")
    }

    fun purgeLivingHeart() {
        livingHeart.purgeCorruption(0.25f)
        diagnostics.record(DiagnosticLevel.Info, "LivingHeart", "Purged organic corruption.", world.tick)
        refreshState(banner = "Living Heart corruption purged")
    }

    fun feedEndlessHunger(amount: Float = 20f) {
        val consumed = endlessHunger.feed(amount)
        diagnostics.record(DiagnosticLevel.Info, "EndlessHunger", "Appeased hunger by ${"%.1f".format(consumed)}.", world.tick)
        refreshState(banner = "Endless Hunger fed (-${consumed.toInt()} hunger)")
    }

    fun registerDreamer() {
        val names = listOf("Warden Soren", "Seer Maren", "Cantor Vael", "Scribe Tessa", "Anchor Kael")
        val name = "${names[(dreamerCounter - 1) % names.size]} #$dreamerCounter"
        dreamerCounter++
        dreamingPrison.registerDreamer(name, resistance = 52f)
        diagnostics.record(DiagnosticLevel.Info, "DreamingPrison", "Registered dreamer $name.", world.tick)
        refreshState(banner = "Registered $name")
    }

    fun sootheDreamers() {
        dreamingPrison.sootheDreamers()
        diagnostics.record(DiagnosticLevel.Info, "DreamingPrison", "Soothed dreamers and reduced world nightmare.", world.tick)
        refreshState(banner = "Dreaming Prison nightmare eased")
    }

    fun stabilizeBlackArchive() {
        blackArchive.stabilizeEntities()
        blackArchive.setContained(false)
        diagnostics.record(DiagnosticLevel.Info, "BlackArchive", "Archive entities stabilized and containment released.", world.tick)
        refreshState(banner = "Black Archive stabilized")
    }

    fun adjustNpcPressure(npcId: String, pressure: Float) {
        whisperingDeep.adjustNpcPressure(npcId, pressure)
        refreshState()
    }

    fun triggerAbility(abilityId: String) {
        val ability = AnthologyCatalog.defaultAbilities.find { it.id == abilityId } ?: return
        val currentTime = world.tick * scheduler.fixedStepSeconds
        val executed = abilityRuntime.tryExecute(ability, world.resonance, currentTime)
        if (executed) {
            simulationService.recalculateThreat()
            diagnostics.record(
                DiagnosticLevel.Info,
                "Ability",
                "Executed ${ability.displayName} (${ability.delivery.label}).",
                world.tick
            )
            persistence.append(world.tick, "AbilityExecuted", ability.displayName)
            refreshState(banner = "Cast ${ability.displayName}")
        } else {
            val remaining = abilityRuntime.remainingCooldown(ability, currentTime)
            refreshState(banner = "${ability.displayName} cooling down (${"%.1f".format(remaining)}s)")
        }
    }

    fun addGraphNode() {
        val kinds = listOf(GraphNodeKind.Ritual, GraphNodeKind.Event, GraphNodeKind.Relic, GraphNodeKind.Gate)
        val kind = kinds[(nodeCounter - 1) % kinds.size]
        val pos = GraphPosition(
            x = 0.2f + ((nodeCounter * 29) % 60) / 100f,
            y = 0.25f + ((nodeCounter * 37) % 55) / 100f
        )
        val newNode = graphAsset.addNode(
            kind = kind,
            displayName = "${kind.name} #$nodeCounter",
            position = pos,
            initialResonance = ResonanceProfile().apply { set(ResonanceChannel.Gate, 10f) }
        )
        nodeCounter++
        val anchor = graphAsset.nodes.firstOrNull()
        if (anchor != null && anchor.id != newNode.id) {
            graphAsset.addEdge(anchor.id, newNode.id, ResonanceChannel.Knowledge, 0.16f)
        }
        rebuildRuntimeGraph()
        diagnostics.record(DiagnosticLevel.Info, "Graph", "Added node ${newNode.displayName}.", world.tick)
        refreshState(banner = "Added graph node ${newNode.displayName}")
    }

    fun toggleTestInvalidEdge() {
        val brokenId = "edge-broken-test"
        val existing = graphAsset.edges.any { it.id == brokenId }
        if (existing) {
            graphAsset.removeEdge(brokenId)
            rebuildRuntimeGraph()
            refreshState(banner = "Removed invalid edge; graph valid")
        } else {
            val source = graphAsset.nodes.firstOrNull()?.id ?: "node-anchor"
            graphAsset.addEdge(source, "missing-target-node", ResonanceChannel.Void, 1.0f, id = brokenId)
            rebuildRuntimeGraph()
            refreshState(banner = "Injected dangling edge to test GraphValidator")
        }
    }

    fun validateGraphNow() {
        validationIssues = GraphValidator.validate(graphAsset)
        val msg = if (validationIssues.isEmpty()) {
            "Graph validation passed (0 issues)."
        } else {
            "Graph validation found ${validationIssues.size} issue(s)."
        }
        diagnostics.record(
            if (GraphValidator.hasErrors(validationIssues)) DiagnosticLevel.Error else DiagnosticLevel.Info,
            "Validator",
            msg,
            world.tick
        )
        refreshState(banner = msg)
    }

    fun stepGraphOnly() {
        val g = runtimeGraph
        if (g == null) {
            refreshState(banner = "Fix graph validation errors before stepping.")
            return
        }
        g.step(1.0f)
        diagnostics.record(DiagnosticLevel.Info, "Graph", "Propagated resonance across ${graphAsset.edges.size} edge(s).", world.tick)
        refreshState(banner = "Stepped resonance graph (+1.0s)")
    }

    private fun rebuildRuntimeGraph() {
        validationIssues = GraphValidator.validate(graphAsset)
        runtimeGraph = if (GraphValidator.hasErrors(validationIssues)) {
            null
        } else {
            RuntimeGraph(graphAsset)
        }
    }

    fun saveSnapshot() {
        runCatching {
            val snapshot = persistence.capture(world)
            persistence.saveToFile(snapshot, saveFile)
            diagnostics.record(DiagnosticLevel.Info, "Persistence", "Saved snapshot ${snapshot.saveId} at tick ${world.tick}.", world.tick)
            persistence.append(world.tick, "SnapshotSaved", snapshot.saveId)
            refreshState(banner = "Snapshot saved (tick ${world.tick})")
        }.onFailure { err ->
            diagnostics.record(DiagnosticLevel.Error, "Persistence", err.message ?: "Save failed", world.tick)
            refreshState(banner = "Save failed: ${err.message}")
        }
    }

    fun loadSnapshot() {
        if (!saveFile.exists()) {
            refreshState(banner = "No saved snapshot on device yet.")
            return
        }
        runCatching {
            stopLoop()
            val snapshot = persistence.loadFromFile(saveFile)
            simulationService.shutdown()
            ritualService.shutdown()

            world = snapshot.world
            scheduler.reset(world.tick)
            persistence.restoreJournal(snapshot.journal)
            simulationService = createSimulationService().also { it.initialize() }
            ritualService = createRitualService().also { it.initialize() }

            diagnostics.record(DiagnosticLevel.Info, "Persistence", "Restored snapshot ${snapshot.saveId} (tick ${world.tick}).", world.tick)
            refreshState(isRunning = false, banner = "Restored snapshot at tick ${world.tick}")
        }.onFailure { err ->
            diagnostics.record(DiagnosticLevel.Error, "Persistence", err.message ?: "Restore failed", world.tick)
            refreshState(banner = "Restore failed: ${err.message}")
        }
    }

    fun openSnapshotJsonPreview() {
        val snapshot = persistence.capture(world)
        snapshotPreview = persistence.toJson(snapshot, prettyPrint = true)
        refreshState()
    }

    fun closeSnapshotJsonPreview() {
        snapshotPreview = null
        refreshState()
    }

    fun resetSimulation() {
        stopLoop()
        simulationService.shutdown()
        ritualService.shutdown()
        scheduler.reset(0L)
        abilityRuntime.reset()

        world = createInitialWorld()
        graphAsset = createInitialGraph()
        rebuildRuntimeGraph()
        livingHeart = LivingHeartController()
        endlessHunger = EndlessHungerController()
        dreamingPrison = DreamingPrisonController()
        blackArchive = BlackArchiveController()
        whisperingDeep = WhisperingDeepController()
        wireArchetypeCallbacks()

        simulationService = createSimulationService().also { it.initialize() }
        ritualService = createRitualService().also { it.initialize() }
        lastRitualResult = null
        diagnostics.record(DiagnosticLevel.Info, "Runtime", "Simulation reset to initial seed ${world.seed}.", 0L)
        persistence.append(0L, "Reset", "World reset to tick 0.")
        refreshState(isRunning = false, banner = "Simulation reset")
    }

    fun clearDiagnostics() {
        diagnostics.clear()
        refreshState()
    }

    fun clearBanner() {
        _uiState.value = _uiState.value.copy(bannerMessage = null)
    }

    private fun refreshState(
        isRunning: Boolean = simLoopJob != null,
        banner: String? = null
    ) {
        _uiState.value = buildUiState(isRunning = isRunning, banner = banner)
    }

    private fun buildUiState(isRunning: Boolean, banner: String?): OldGodsUiState {
        val currentTime = world.tick * scheduler.fixedStepSeconds
        val nodeSnapshots = graphAsset.nodes.map { node ->
            val profile = runCatching { runtimeGraph?.getNodeState(node.id) }.getOrNull() ?: node.resonance
            val pairs = ResonanceChannel.entries.map { it to profile[it] }
            val dominant = pairs.maxByOrNull { it.second } ?: (ResonanceChannel.Knowledge to 0f)
            GraphNodeSnapshot(
                data = node,
                magnitude = profile.normalizedMagnitude(),
                dominantChannel = dominant.first,
                dominantValue = dominant.second
            )
        }

        return OldGodsUiState(
            isRunning = isRunning,
            seed = world.seed,
            tick = world.tick,
            elapsedTime = currentTime,
            threat = world.threat,
            normalizedMagnitude = world.resonance.normalizedMagnitude(),
            resonance = world.resonance.snapshotMap(),
            cults = world.cults.map { it.copy() },
            hasSavedSnapshot = saveFile.exists(),
            snapshotJsonPreview = snapshotPreview,
            selectedArchetype = selectedArchetype,
            livingHeart = LivingHeartUiState(
                contained = livingHeart.contained,
                corruption = livingHeart.corruption,
                state = livingHeart.state,
                pulsePhase = livingHeart.pulsePhase,
                growths = livingHeart.growths,
                resonance = livingHeart.localResonance.snapshotMap()
            ),
            endlessHunger = EndlessHungerUiState(
                contained = endlessHunger.contained,
                hunger = endlessHunger.hunger,
                rage = endlessHunger.rage,
                phase = endlessHunger.phase,
                resonance = endlessHunger.localResonance.snapshotMap()
            ),
            dreamingPrison = DreamingPrisonUiState(
                contained = dreamingPrison.contained,
                worldNightmare = dreamingPrison.worldNightmare,
                dreamers = dreamingPrison.dreamers,
                recentWhispers = dreamingPrison.recentWhispers,
                resonance = dreamingPrison.localResonance.snapshotMap()
            ),
            blackArchive = BlackArchiveUiState(
                contained = blackArchive.contained,
                generation = blackArchive.generation,
                entities = blackArchive.entities,
                lastContainmentReason = blackArchive.lastContainmentReason,
                resonance = blackArchive.localResonance.snapshotMap()
            ),
            whisperingDeep = WhisperingDeepUiState(
                contained = whisperingDeep.contained,
                npcs = whisperingDeep.npcs,
                resonance = whisperingDeep.localResonance.snapshotMap()
            ),
            abilities = AnthologyCatalog.defaultAbilities.map { def ->
                AbilityUiItem(
                    definition = def,
                    remainingCooldown = abilityRuntime.remainingCooldown(def, currentTime),
                    isReady = abilityRuntime.isReady(def, currentTime)
                )
            },
            rituals = ritualCatalog.map { def ->
                RitualUiItem(
                    definition = def,
                    checkResult = ritualService.canExecute(def),
                    isCompleted = def.id in world.completedRitualIds
                )
            },
            lastRitualResult = lastRitualResult,
            graphNodes = nodeSnapshots,
            graphEdges = graphAsset.edges,
            validationIssues = validationIssues,
            graphHasInvalidEdge = graphAsset.edges.any { it.id == "edge-broken-test" },
            diagnostics = diagnostics.entries.reversed(),
            journal = persistence.journal.reversed(),
            bannerMessage = banner
        )
    }

    override fun onCleared() {
        stopLoop()
        simulationService.shutdown()
        ritualService.shutdown()
        scheduler.shutdown()
        eventBus.shutdown()
        persistence.shutdown()
        diagnostics.shutdown()
        super.onCleared()
    }
}
