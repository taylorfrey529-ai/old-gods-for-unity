package com.example.core

import kotlinx.serialization.Serializable
import kotlin.math.sqrt

@Serializable
enum class ResonanceChannel(val label: String) {
    Madness("Madness"),
    Knowledge("Knowledge"),
    Corruption("Corruption"),
    Dream("Dream"),
    Void("Void"),
    Gate("Gate"),
    Fate("Fate"),
    Spawn("Spawn"),
    Ocean("Ocean"),
    Time("Time")
}

@Serializable
data class ResonanceValue(
    val channel: ResonanceChannel,
    val value: Float
)

@Serializable
class ResonanceProfile(
    private val values: MutableList<ResonanceValue> = mutableListOf()
) {
    val entries: List<ResonanceValue> get() = values.toList()

    operator fun get(channel: ResonanceChannel): Float {
        val idx = values.indexOfFirst { it.channel == channel }
        return if (idx >= 0) values[idx].value else 0f
    }

    operator fun set(channel: ResonanceChannel, value: Float) {
        val idx = values.indexOfFirst { it.channel == channel }
        val item = ResonanceValue(channel, value)
        if (idx >= 0) values[idx] = item else values.add(item)
    }

    fun add(channel: ResonanceChannel, delta: Float): Float {
        val next = get(channel) + delta
        set(channel, next)
        return next
    }

    fun clamp(minimum: Float, maximum: Float) {
        for (i in values.indices) {
            val item = values[i]
            values[i] = item.copy(value = item.value.coerceIn(minimum, maximum))
        }
    }

    fun normalizedMagnitude(expectedMaximum: Float = 100f): Float {
        require(expectedMaximum > 0f) { "expectedMaximum must be positive" }
        var sum = 0f
        val channels = ResonanceChannel.entries
        for (channel in channels) {
            val normalized = (get(channel) / expectedMaximum).coerceIn(0f, 1f)
            sum += normalized * normalized
        }
        return sqrt(sum / channels.size)
    }

    fun clone(): ResonanceProfile = ResonanceProfile(values.toMutableList())

    fun snapshotMap(): Map<ResonanceChannel, Float> =
        ResonanceChannel.entries.associateWith { get(it) }
}
