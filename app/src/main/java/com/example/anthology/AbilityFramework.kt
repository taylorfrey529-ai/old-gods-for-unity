package com.example.anthology

import com.example.core.ResonanceChannel
import com.example.core.ResonanceProfile
import kotlinx.serialization.Serializable
import kotlin.math.max

@Serializable
enum class AbilityDelivery(val label: String) {
    Self("Self"),
    Target("Target"),
    Radius("Radius"),
    World("World")
}

@Serializable
data class AbilityEffect(
    val channel: ResonanceChannel,
    val amount: Float
)

@Serializable
data class AbilityDefinition(
    val id: String,
    val displayName: String,
    val description: String,
    val delivery: AbilityDelivery,
    val cooldownSeconds: Float = 2f,
    val effects: List<AbilityEffect> = emptyList()
)

class AbilityRuntime {
    private val nextReadyTimes = mutableMapOf<String, Float>()

    fun isReady(ability: AbilityDefinition, currentTime: Float): Boolean {
        val readyAt = nextReadyTimes[ability.id] ?: return true
        return currentTime >= readyAt
    }

    fun remainingCooldown(ability: AbilityDefinition, currentTime: Float): Float {
        val readyAt = nextReadyTimes[ability.id] ?: return 0f
        return max(0f, readyAt - currentTime)
    }

    fun tryExecute(
        ability: AbilityDefinition,
        target: ResonanceProfile,
        currentTime: Float
    ): Boolean {
        if (!isReady(ability, currentTime)) return false
        for (effect in ability.effects) {
            target.add(effect.channel, effect.amount)
        }
        nextReadyTimes[ability.id] = currentTime + ability.cooldownSeconds
        return true
    }

    fun reset() {
        nextReadyTimes.clear()
    }
}

object AnthologyCatalog {
    val defaultAbilities: List<AbilityDefinition> = listOf(
        AbilityDefinition(
            id = "ability-astral-probe",
            displayName = "Astral Probe",
            description = "Channels forbidden catalogued geometry into Knowledge and Time.",
            delivery = AbilityDelivery.Self,
            cooldownSeconds = 2.0f,
            effects = listOf(
                AbilityEffect(ResonanceChannel.Knowledge, 8f),
                AbilityEffect(ResonanceChannel.Time, 3f)
            )
        ),
        AbilityDefinition(
            id = "ability-abyssal-tide",
            displayName = "Abyssal Tide",
            description = "Surges Ocean and Void resonance across the local observatory.",
            delivery = AbilityDelivery.Radius,
            cooldownSeconds = 3.5f,
            effects = listOf(
                AbilityEffect(ResonanceChannel.Ocean, 10f),
                AbilityEffect(ResonanceChannel.Void, 6f)
            )
        ),
        AbilityDefinition(
            id = "ability-dream-fracture",
            displayName = "Dream Fracture",
            description = "Amplifies Dream and Madness channels while eroding waking borders.",
            delivery = AbilityDelivery.Target,
            cooldownSeconds = 4.0f,
            effects = listOf(
                AbilityEffect(ResonanceChannel.Dream, 12f),
                AbilityEffect(ResonanceChannel.Madness, 5f)
            )
        ),
        AbilityDefinition(
            id = "ability-gate-convergence",
            displayName = "Gate Convergence",
            description = "Bends Fate and opens Gate harmonics across the simulation world.",
            delivery = AbilityDelivery.World,
            cooldownSeconds = 6.0f,
            effects = listOf(
                AbilityEffect(ResonanceChannel.Gate, 14f),
                AbilityEffect(ResonanceChannel.Fate, 9f)
            )
        )
    )
}
