package com.example.anthology

import com.example.core.ResonanceChannel
import com.example.core.ResonanceProfile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

abstract class CosmicArchetypeController(
    val id: String,
    val title: String,
    val subtitle: String
) {
    val localResonance: ResonanceProfile = ResonanceProfile()
    private var _contained: Boolean = false
    val contained: Boolean get() = _contained

    fun setContained(value: Boolean) {
        _contained = value
        onContainmentChanged(value)
    }

    fun stepIfActive(deltaTime: Float) {
        if (!contained) {
            tickArchetype(deltaTime)
        }
    }

    abstract fun tickArchetype(deltaTime: Float)
    protected open fun onContainmentChanged(contained: Boolean) = Unit
}

// 1. Living Heart Archetype
enum class GrowthState(val label: String) {
    Dormant("Dormant"),
    Whispering("Whispering"),
    Awakening("Awakening"),
    Spreading("Spreading"),
    Ascendant("Ascendant")
}

data class OrganicGrowthNode(
    val angleRad: Float,
    val radiusFraction: Float,
    val scale: Float
)

class LivingHeartController(
    private val rng: Random = Random(101)
) : CosmicArchetypeController(
    id = "archetype-living-heart",
    title = "Living Heart",
    subtitle = "Organic corruption spread, pulse harmonics & spawned growths"
) {
    var corruption: Float = 0.12f
        private set
    val growthRate: Float = 0.015f
    val instability: Float = 0.35f
    val maximumGrowths: Int = 25
    var state: GrowthState = GrowthState.Dormant
        private set
    var pulsePhase: Float = 0f
        private set

    private val _growths = mutableListOf<OrganicGrowthNode>()
    val growths: List<OrganicGrowthNode> get() = _growths.toList()

    init {
        evaluateState()
        localResonance[ResonanceChannel.Corruption] = corruption * 100f
    }

    override fun tickArchetype(deltaTime: Float) {
        val dt = max(0f, deltaTime)
        corruption = (corruption + growthRate * dt).coerceIn(0f, 1f)
        localResonance[ResonanceChannel.Corruption] = corruption * 100f
        pulsePhase = (pulsePhase + dt * 3f) % (2f * PI.toFloat())
        evaluateState()
        trySpawnGrowth(dt)
    }

    fun purgeCorruption(amount: Float = 0.25f) {
        corruption = (corruption - amount).coerceIn(0f, 1f)
        localResonance[ResonanceChannel.Corruption] = corruption * 100f
        if (_growths.size > 3) {
            repeat(3) { _growths.removeAt(_growths.lastIndex) }
        }
        evaluateState()
    }

    private fun evaluateState() {
        state = when {
            corruption >= 0.85f -> GrowthState.Ascendant
            corruption >= 0.6f -> GrowthState.Spreading
            corruption >= 0.4f -> GrowthState.Awakening
            corruption >= 0.2f -> GrowthState.Whispering
            else -> GrowthState.Dormant
        }
    }

    private fun trySpawnGrowth(deltaTime: Float) {
        if (_growths.size >= maximumGrowths) return
        if (rng.nextFloat() >= corruption * instability * deltaTime) return
        _growths.add(
            OrganicGrowthNode(
                angleRad = rng.nextFloat() * (2f * PI.toFloat()),
                radiusFraction = 0.25f + rng.nextFloat() * 0.65f,
                scale = 0.6f + rng.nextFloat() * 0.9f
            )
        )
    }
}

// 2. Endless Hunger Archetype
enum class HungerPhase(val label: String) {
    Sealed("Sealed"),
    Stirring("Stirring"),
    Devouring("Devouring"),
    Unbound("Unbound")
}

class EndlessHungerController : CosmicArchetypeController(
    id = "archetype-endless-hunger",
    title = "Endless Hunger",
    subtitle = "Escalating hunger/rage cycles & appeasement feeding"
) {
    var hunger: Float = 18f
        private set
    var rage: Float = 4f
        private set
    val hungerPerSecond: Float = 1.2f
    val ragePerHunger: Float = 0.28f
    var phase: HungerPhase = HungerPhase.Sealed
        private set

    init {
        evaluatePhase()
        syncResonance()
    }

    override fun tickArchetype(deltaTime: Float) {
        val dt = max(0f, deltaTime)
        hunger = (hunger + hungerPerSecond * dt).coerceIn(0f, 100f)
        rage = (rage + hungerPerSecond * ragePerHunger * dt).coerceIn(0f, 100f)
        evaluatePhase()
        syncResonance()
    }

    fun feed(amount: Float): Float {
        val consumed = amount.coerceIn(0f, hunger)
        hunger -= consumed
        rage = max(0f, rage - consumed * 0.5f)
        evaluatePhase()
        syncResonance()
        return consumed
    }

    private fun evaluatePhase() {
        phase = when {
            hunger >= 90f -> HungerPhase.Unbound
            hunger >= 60f -> HungerPhase.Devouring
            hunger >= 25f -> HungerPhase.Stirring
            else -> HungerPhase.Sealed
        }
    }

    private fun syncResonance() {
        localResonance[ResonanceChannel.Spawn] = hunger
        localResonance[ResonanceChannel.Corruption] = rage
    }
}

// 3. Dreaming Prison Archetype
data class DreamerState(
    val name: String,
    val clarity: Float = 100f,
    val nightmare: Float = 0f,
    val resistance: Float = 50f
) {
    val isOverwhelmed: Boolean get() = clarity <= 0f || nightmare >= 100f
}

data class WhisperEvent(
    val dreamerName: String,
    val message: String
)

class DreamingPrisonController(
    private val rng: Random = Random(202)
) : CosmicArchetypeController(
    id = "archetype-dreaming-prison",
    title = "Dreaming Prison",
    subtitle = "World nightmare drift, dreamer clarity & whisper stream"
) {
    private val _dreamers = mutableListOf(
        DreamerState(name = "Archivist Lyra", clarity = 92f, nightmare = 14f, resistance = 55f),
        DreamerState(name = "Sentinel Corvus", clarity = 84f, nightmare = 22f, resistance = 40f),
        DreamerState(name = "Navigator Orin", clarity = 96f, nightmare = 8f, resistance = 68f)
    )
    val dreamers: List<DreamerState> get() = _dreamers.toList()

    var worldNightmare: Float = 45f
        private set
    val nightmareGrowthPerSecond: Float = 1.4f

    private val whisperPool = listOf(
        "The walls remember.",
        "Silence is listening.",
        "A door waits behind the dream.",
        "The stars have shifted by one degree.",
        "Every mirror keeps a second archive."
    )

    private val _recentWhispers = mutableListOf<WhisperEvent>()
    val recentWhispers: List<WhisperEvent> get() = _recentWhispers.toList()

    var onWhisper: ((DreamerState, String) -> Unit)? = null

    init {
        localResonance[ResonanceChannel.Dream] = worldNightmare * 0.1f
    }

    override fun tickArchetype(deltaTime: Float) {
        val dt = max(0f, deltaTime)
        worldNightmare = (worldNightmare + nightmareGrowthPerSecond * dt).coerceIn(0f, 1000f)
        localResonance[ResonanceChannel.Dream] = worldNightmare * 0.1f

        for (i in _dreamers.indices) {
            val dreamer = _dreamers[i]
            if (dreamer.isOverwhelmed) continue

            var pulse = 0.1f + rng.nextFloat() * 1.4f
            pulse *= 1f + worldNightmare / 500f
            pulse *= (1f - dreamer.resistance / 100f).coerceIn(0f, 1f)

            val nextNightmare = (dreamer.nightmare + pulse * dt).coerceIn(0f, 100f)
            val nextClarity = (dreamer.clarity - pulse * 0.5f * dt).coerceIn(0f, 100f)
            val updated = dreamer.copy(nightmare = nextNightmare, clarity = nextClarity)
            _dreamers[i] = updated

            val chance = (updated.nightmare / 100f) * dt * 0.6f
            if (rng.nextFloat() < chance) {
                val line = whisperPool[rng.nextInt(whisperPool.size)]
                _recentWhispers.add(0, WhisperEvent(updated.name, line))
                if (_recentWhispers.size > 12) _recentWhispers.removeAt(_recentWhispers.lastIndex)
                onWhisper?.invoke(updated, line)
            }
        }
    }

    fun registerDreamer(name: String, resistance: Float = 50f) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || _dreamers.any { it.name.equals(trimmed, ignoreCase = true) }) return
        _dreamers.add(DreamerState(name = trimmed, resistance = resistance.coerceIn(10f, 90f)))
    }

    fun sootheDreamers() {
        worldNightmare = max(0f, worldNightmare - 35f)
        for (i in _dreamers.indices) {
            val d = _dreamers[i]
            _dreamers[i] = d.copy(
                clarity = (d.clarity + 18f).coerceIn(0f, 100f),
                nightmare = (d.nightmare - 18f).coerceIn(0f, 100f)
            )
        }
        localResonance[ResonanceChannel.Dream] = worldNightmare * 0.1f
    }
}

// 4. Black Archive Archetype
enum class KnowledgeAffinity(val label: String) {
    History("History"),
    Dreams("Dreams"),
    Stars("Stars"),
    Biology("Biology"),
    Geometry("Geometry"),
    Language("Language"),
    Time("Time"),
    Unknown("Unknown")
}

data class ArchiveEntity(
    val name: String,
    val curiosity: Float = 0.5f,
    val adaptation: Float = 0.5f,
    val stability: Float = 1f,
    val intelligence: Float = 0.5f,
    val affinity: KnowledgeAffinity = KnowledgeAffinity.Geometry,
    val memories: List<String> = emptyList()
)

class BlackArchiveController : CosmicArchetypeController(
    id = "archetype-black-archive",
    title = "Black Archive",
    subtitle = "Generational cataloguing, knowledge drift & stability containment"
) {
    private val _entities = mutableListOf(
        ArchiveEntity("Codex-01", curiosity = 0.72f, adaptation = 0.65f, stability = 0.88f, intelligence = 0.52f, affinity = KnowledgeAffinity.Geometry),
        ArchiveEntity("Chronicle-07", curiosity = 0.58f, adaptation = 0.54f, stability = 0.94f, intelligence = 0.44f, affinity = KnowledgeAffinity.Time),
        ArchiveEntity("Astrolabe-12", curiosity = 0.81f, adaptation = 0.70f, stability = 0.76f, intelligence = 0.61f, affinity = KnowledgeAffinity.Stars)
    )
    val entities: List<ArchiveEntity> get() = _entities.toList()

    val generationInterval: Float = 1.0f
    val maximumMemoriesPerEntity: Int = 64
    val containmentStability: Float = 0.15f

    private var timer: Float = 0f
    var generation: Int = 0
        private set
    var lastContainmentReason: String? = null
        private set

    var onContainmentTriggered: ((String) -> Unit)? = null

    init {
        syncResonance()
    }

    override fun tickArchetype(deltaTime: Float) {
        timer += max(0f, deltaTime)
        while (timer >= generationInterval) {
            timer -= generationInterval
            simulateGeneration()
            if (contained) return
        }
    }

    fun stabilizeEntities() {
        for (i in _entities.indices) {
            val e = _entities[i]
            _entities[i] = e.copy(stability = (e.stability + 0.25f).coerceIn(0f, 1f))
        }
        lastContainmentReason = null
    }

    private fun simulateGeneration() {
        generation++
        for (i in _entities.indices) {
            val entity = _entities[i]
            val nextIntelligence = (entity.intelligence + entity.curiosity * entity.adaptation * 0.01f).coerceIn(0f, 1f)
            val nextStability = (entity.stability - nextIntelligence * 0.004f).coerceIn(0f, 1f)
            val updatedMemories = if (entity.memories.size < maximumMemoriesPerEntity) {
                entity.memories + "Gen $generation: catalogued ${entity.affinity.label} pattern"
            } else {
                entity.memories
            }
            val updated = entity.copy(
                intelligence = nextIntelligence,
                stability = nextStability,
                memories = updatedMemories
            )
            _entities[i] = updated

            if (updated.stability <= containmentStability) {
                val reason = "Archive entity '${updated.name}' crossed the stability boundary."
                lastContainmentReason = reason
                setContained(true)
                onContainmentTriggered?.invoke(reason)
                return
            }
        }
        syncResonance()
    }

    private fun syncResonance() {
        val average = if (_entities.isEmpty()) 0f else _entities.sumOf { it.intelligence.toDouble() }.toFloat() / _entities.size
        localResonance[ResonanceChannel.Knowledge] = average * 100f
        localResonance[ResonanceChannel.Time] = generation.toFloat()
    }
}

// 5. Whispering Deep Archetype (Fictional in-game NPC state only)
enum class FictionalNpcDirective(val label: String) {
    Observe("Observe"),
    Guide("Guide"),
    Stabilize("Stabilize"),
    Predict("Predict"),
    Isolate("Isolate")
}

data class FictionalNpcState(
    val id: String,
    val stability: Float = 1f,
    val aggression: Float = 0.2f,
    val adaptation: Float = 0.3f,
    val recursivePressure: Float = 0.25f,
    val directive: FictionalNpcDirective = FictionalNpcDirective.Observe
)

class WhisperingDeepController : CosmicArchetypeController(
    id = "archetype-whispering-deep",
    title = "Whispering Deep",
    subtitle = "Fictional in-game NPC directive & collapse prediction matrix"
) {
    private val _npcs = mutableListOf(
        FictionalNpcState("Harbor Warden (NPC)", stability = 0.82f, aggression = 0.24f, adaptation = 0.42f, recursivePressure = 0.35f),
        FictionalNpcState("Tide Cartographer (NPC)", stability = 0.44f, aggression = 0.38f, adaptation = 0.56f, recursivePressure = 0.62f),
        FictionalNpcState("Deep Relay Automaton (NPC)", stability = 0.68f, aggression = 0.72f, adaptation = 0.68f, recursivePressure = 0.88f)
    )
    val npcs: List<FictionalNpcState> get() = _npcs.toList()

    val stabilizationPerSecond: Float = 0.05f
    val containmentThreshold: Float = 0.85f

    init {
        syncResonance()
    }

    override fun tickArchetype(deltaTime: Float) {
        val dt = max(0f, deltaTime)
        for (i in _npcs.indices) {
            val npc = _npcs[i]
            val collapse = predictCollapseProbability(npc)
            val updated = when {
                collapse >= containmentThreshold -> npc.copy(
                    directive = FictionalNpcDirective.Isolate,
                    recursivePressure = max(0f, npc.recursivePressure - stabilizationPerSecond * dt)
                )
                npc.stability < 0.5f -> npc.copy(
                    directive = FictionalNpcDirective.Stabilize,
                    stability = (npc.stability + stabilizationPerSecond * dt).coerceIn(0f, 1f)
                )
                else -> npc.copy(
                    directive = FictionalNpcDirective.Observe
                )
            }
            _npcs[i] = updated
        }
        syncResonance()
    }

    fun adjustNpcPressure(npcId: String, pressure: Float) {
        val idx = _npcs.indexOfFirst { it.id == npcId }
        if (idx < 0) return
        _npcs[idx] = _npcs[idx].copy(recursivePressure = pressure.coerceIn(0f, 1f))
        syncResonance()
    }

    private fun syncResonance() {
        val average = if (_npcs.isEmpty()) 0f else _npcs.sumOf { it.recursivePressure.toDouble() }.toFloat() / _npcs.size
        localResonance[ResonanceChannel.Void] = average * 100f
        localResonance[ResonanceChannel.Fate] = average * 50f
    }

    companion object {
        fun predictCollapseProbability(npc: FictionalNpcState): Float =
            (npc.aggression * 0.35f + npc.adaptation * 0.25f + npc.recursivePressure * 0.4f).coerceIn(0f, 1f)
    }
}
