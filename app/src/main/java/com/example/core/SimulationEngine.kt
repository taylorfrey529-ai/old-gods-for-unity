package com.example.core

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

@Serializable
enum class ThreatTier(val label: String) {
    Dormant("Dormant"),
    Uneasy("Uneasy"),
    Unstable("Unstable"),
    Critical("Critical"),
    Apocalyptic("Apocalyptic")
}

@Serializable
data class ResonanceCost(
    val channel: ResonanceChannel,
    val amount: Float
)

@Serializable
data class ResonanceChange(
    val channel: ResonanceChannel,
    val amount: Float
)

@Serializable
data class RitualDefinition(
    val id: String,
    val displayName: String,
    val description: String,
    val costs: List<ResonanceCost> = emptyList(),
    val successChanges: List<ResonanceChange> = emptyList(),
    val baseSuccessChance: Float = 0.75f,
    val oneTimeOnly: Boolean = false
)

@Serializable
data class CultState(
    val cultId: String,
    val displayName: String = cultId,
    var members: Float = 5f,
    var exposure: Float = 0f,
    val favoredChannel: ResonanceChannel = ResonanceChannel.Knowledge
)

@Serializable
data class SimulationWorld(
    var seed: Int = 1,
    var tick: Long = 0L,
    var threat: ThreatTier = ThreatTier.Dormant,
    var resonance: ResonanceProfile = ResonanceProfile(),
    val cults: MutableList<CultState> = mutableListOf(),
    val completedRitualIds: MutableList<String> = mutableListOf(),
    val triggeredEventIds: MutableList<String> = mutableListOf()
)

data class SimulationTicked(val tick: Long, val threat: ThreatTier)

data class RitualResolved(
    val ritualId: String,
    val ritualName: String,
    val succeeded: Boolean,
    val roll: Float
)

class SimulationService(
    val world: SimulationWorld,
    private val scheduler: DeterministicScheduler,
    private val eventBus: EventBus,
    private val diagnostics: DiagnosticsService,
    private val graphProvider: () -> RuntimeGraph? = { null }
) : RuntimeService() {

    override val name: String = "Simulation"
    private val tickHandler: (Long, Float) -> Unit = { tick, deltaTime -> onTick(tick, deltaTime) }

    override fun onInitialize() {
        scheduler.addTickListener(tickHandler)
        diagnostics.record(DiagnosticLevel.Info, "Simulation", "Simulation initialized.", world.tick)
    }

    override fun onShutdown() {
        scheduler.removeTickListener(tickHandler)
    }

    private fun onTick(tick: Long, deltaTime: Float) {
        world.tick = tick
        graphProvider()?.step(deltaTime)
        updateCults(deltaTime)
        updateThreat()
        eventBus.publish(SimulationTicked(world.tick, world.threat))
    }

    private fun updateCults(deltaTime: Float) {
        for (cult in world.cults) {
            cult.members = max(0f, cult.members + 0.05f * deltaTime)
            cult.exposure = min(1f, cult.exposure + cult.members * 0.0001f * deltaTime)
            world.resonance.add(cult.favoredChannel, cult.members * 0.0005f * deltaTime)
        }
    }

    fun recalculateThreat() = updateThreat()

    private fun updateThreat() {
        val magnitude = world.resonance.normalizedMagnitude()
        val next = when {
            magnitude >= 0.8f -> ThreatTier.Apocalyptic
            magnitude >= 0.6f -> ThreatTier.Critical
            magnitude >= 0.4f -> ThreatTier.Unstable
            magnitude >= 0.2f -> ThreatTier.Uneasy
            else -> ThreatTier.Dormant
        }
        if (next != world.threat) {
            world.threat = next
            diagnostics.record(DiagnosticLevel.Info, "Threat", "Threat changed to ${next.label}.", world.tick)
        }
    }
}

sealed interface RitualCheckResult {
    data object Ready : RitualCheckResult
    data class Blocked(val reason: String) : RitualCheckResult
}

class RitualService(
    private val world: SimulationWorld,
    private val eventBus: EventBus,
    private val diagnostics: DiagnosticsService
) : RuntimeService() {

    override val name: String = "Rituals"

    fun canExecute(ritual: RitualDefinition): RitualCheckResult {
        if (ritual.oneTimeOnly && ritual.id in world.completedRitualIds) {
            return RitualCheckResult.Blocked("This one-time ritual has already completed.")
        }
        for (cost in ritual.costs) {
            if (world.resonance[cost.channel] < cost.amount) {
                return RitualCheckResult.Blocked("Insufficient ${cost.channel.label} resonance (need ${cost.amount.toInt()}).")
            }
        }
        return RitualCheckResult.Ready
    }

    fun execute(ritual: RitualDefinition): RitualResolved {
        val check = canExecute(ritual)
        if (check is RitualCheckResult.Blocked) {
            throw IllegalStateException(check.reason)
        }

        for (cost in ritual.costs) {
            world.resonance.add(cost.channel, -cost.amount)
        }

        val combinedSeed = world.seed xor StableHash.fnv1a(ritual.id) xor world.tick.toInt()
        val roll = Random(combinedSeed).nextFloat()
        val succeeded = roll <= ritual.baseSuccessChance

        if (succeeded) {
            for (change in ritual.successChanges) {
                world.resonance.add(change.channel, change.amount)
            }
            if (ritual.id !in world.completedRitualIds) {
                world.completedRitualIds.add(ritual.id)
            }
        }

        val result = RitualResolved(ritual.id, ritual.displayName, succeeded, roll)
        eventBus.publish(result)
        diagnostics.record(
            level = if (succeeded) DiagnosticLevel.Info else DiagnosticLevel.Warning,
            channel = "Ritual",
            message = "${ritual.displayName}: ${if (succeeded) "success" else "failure"} (roll ${"%.2f".format(roll)} vs ${"%.2f".format(ritual.baseSuccessChance)})",
            tick = world.tick
        )
        return result
    }

    override fun onInitialize() = Unit
    override fun onShutdown() = Unit
}
