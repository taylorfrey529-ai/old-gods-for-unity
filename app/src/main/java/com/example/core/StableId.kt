package com.example.core

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class StableId(val value: String) {
    init {
        require(value.isNotBlank()) { "A stable ID cannot be empty." }
    }

    val isEmpty: Boolean get() = value.isBlank()

    override fun toString(): String = value

    companion object {
        fun newId(prefix: String = "id"): StableId {
            val raw = UUID.randomUUID().toString().replace("-", "")
            return StableId("$prefix-$raw")
        }
    }
}

object StableHash {
    fun fnv1a(value: String?): Int {
        var hash = 2166136261u
        val source = value.orEmpty()
        for (i in source.indices) {
            hash = hash xor source[i].code.toUInt()
            hash *= 16777619u
        }
        return hash.toInt()
    }
}
