package com.example.core

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.reflect.KClass

abstract class RuntimeService {
    abstract val name: String
    var initialized: Boolean = false
        private set

    fun initialize() {
        if (initialized) return
        initialized = true
        onInitialize()
    }

    fun shutdown() {
        if (!initialized) return
        onShutdown()
        initialized = false
    }

    protected abstract fun onInitialize()
    protected abstract fun onShutdown()
}

class DeterministicScheduler(
    val fixedStepSeconds: Float = 0.1f,
    private val maxStepsPerAdvance: Int = 64
) : RuntimeService() {

    init {
        require(fixedStepSeconds > 0f) { "fixedStepSeconds must be positive" }
        require(maxStepsPerAdvance >= 1) { "maxStepsPerAdvance must be at least 1" }
    }

    override val name: String = "Deterministic Scheduler"
    var tickIndex: Long = 0L
        private set
    private var accumulator: Double = 0.0
    private val listeners = mutableListOf<(Long, Float) -> Unit>()

    fun addTickListener(listener: (Long, Float) -> Unit) {
        listeners.add(listener)
    }

    fun removeTickListener(listener: (Long, Float) -> Unit) {
        listeners.remove(listener)
    }

    fun advance(elapsedSeconds: Double): Int {
        if (!initialized || elapsedSeconds <= 0.0) return 0
        accumulator += elapsedSeconds
        var steps = 0
        while (accumulator + 1e-9 >= fixedStepSeconds && steps < maxStepsPerAdvance) {
            accumulator -= fixedStepSeconds
            tickIndex++
            steps++
            val snapshot = listeners.toList()
            for (listener in snapshot) {
                listener(tickIndex, fixedStepSeconds)
            }
        }
        val cap = fixedStepSeconds.toDouble() * maxStepsPerAdvance
        if (steps == maxStepsPerAdvance && accumulator > cap) {
            accumulator = cap
        }
        return steps
    }

    fun reset(tickIndex: Long = 0L) {
        this.tickIndex = max(0L, tickIndex)
        accumulator = 0.0
    }

    override fun onInitialize() = Unit

    override fun onShutdown() {
        listeners.clear()
        reset()
    }
}

fun interface Subscription {
    fun dispose()
}

class EventBus : RuntimeService() {
    override val name: String = "Event Bus"
    private val handlers = mutableMapOf<KClass<*>, MutableList<(Any) -> Unit>>()

    fun <T : Any> subscribe(type: KClass<T>, handler: (T) -> Unit): Subscription {
        val list = handlers.getOrPut(type) { mutableListOf() }
        val wrapper: (Any) -> Unit = { event ->
            @Suppress("UNCHECKED_CAST")
            handler(event as T)
        }
        list.add(wrapper)
        return Subscription { list.remove(wrapper) }
    }

    inline fun <reified T : Any> subscribe(noinline handler: (T) -> Unit): Subscription =
        subscribe(T::class, handler)

    fun <T : Any> publish(message: T) {
        val list = handlers[message::class] ?: return
        val snapshot = list.toList()
        for (handler in snapshot) {
            handler(message)
        }
    }

    override fun onInitialize() = Unit
    override fun onShutdown() = handlers.clear()
}

@Serializable
enum class DiagnosticLevel {
    Info,
    Warning,
    Error
}

@Serializable
data class DiagnosticEntry(
    val level: DiagnosticLevel,
    val channel: String,
    val message: String,
    val tick: Long = 0L
)

class DiagnosticsService(capacity: Int = 256) : RuntimeService() {
    private val maxCapacity = max(16, capacity)
    private val _entries = mutableListOf<DiagnosticEntry>()

    override val name: String = "Diagnostics"
    val entries: List<DiagnosticEntry> get() = _entries.toList()

    fun record(level: DiagnosticLevel, channel: String, message: String, tick: Long = 0L) {
        if (_entries.size >= maxCapacity) {
            _entries.removeAt(0)
        }
        _entries.add(
            DiagnosticEntry(
                level = level,
                channel = channel.ifBlank { "General" },
                message = message,
                tick = tick
            )
        )
    }

    fun clear() {
        _entries.clear()
    }

    override fun onInitialize() = record(DiagnosticLevel.Info, "Runtime", "Diagnostics initialized.")
    override fun onShutdown() = _entries.clear()
}
