package com.example.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Serializable
data class JournalEntry(
    val tick: Long,
    val eventType: String,
    val payload: String
)

@Serializable
data class SimulationSnapshot(
    val formatVersion: String = "1",
    val saveId: String,
    val createdUtc: String,
    val world: SimulationWorld,
    val journal: List<JournalEntry> = emptyList()
)

class PersistenceService : RuntimeService() {
    private val _journal = mutableListOf<JournalEntry>()
    private val prettyJson = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val compactJson = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val name: String = "Persistence"
    val journal: List<JournalEntry> get() = _journal.toList()

    fun append(tick: Long, eventType: String, payload: String) {
        _journal.add(JournalEntry(tick = tick, eventType = eventType, payload = payload))
        if (_journal.size > 256) {
            _journal.removeAt(0)
        }
    }

    fun restoreJournal(entries: List<JournalEntry>) {
        _journal.clear()
        _journal.addAll(entries)
    }

    fun capture(world: SimulationWorld): SimulationSnapshot {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return SimulationSnapshot(
            saveId = StableId.newId("save").value,
            createdUtc = formatter.format(Date()),
            world = world.copy(
                resonance = world.resonance.clone(),
                cults = world.cults.map { it.copy() }.toMutableList(),
                completedRitualIds = world.completedRitualIds.toMutableList(),
                triggeredEventIds = world.triggeredEventIds.toMutableList()
            ),
            journal = _journal.toList()
        )
    }

    fun toJson(snapshot: SimulationSnapshot, prettyPrint: Boolean = true): String =
        if (prettyPrint) prettyJson.encodeToString(snapshot) else compactJson.encodeToString(snapshot)

    fun fromJson(json: String): SimulationSnapshot {
        require(json.isNotBlank()) { "Snapshot JSON is empty." }
        return prettyJson.decodeFromString(json)
    }

    fun saveToFile(snapshot: SimulationSnapshot, file: File) {
        file.parentFile?.mkdirs()
        val tempFile = File(file.parentFile, "${file.name}.tmp")
        tempFile.writeText(toJson(snapshot, prettyPrint = true))
        if (file.exists()) file.delete()
        tempFile.renameTo(file)
    }

    fun loadFromFile(file: File): SimulationSnapshot {
        require(file.exists()) { "Snapshot file does not exist." }
        return fromJson(file.readText())
    }

    override fun onInitialize() = Unit
    override fun onShutdown() = _journal.clear()
}
