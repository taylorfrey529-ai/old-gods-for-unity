package com.example.core

import kotlinx.serialization.Serializable

@Serializable
enum class GraphNodeKind {
    Entity,
    Cult,
    Ritual,
    Event,
    Manifestation,
    Gate,
    Relic,
    Apocalypse
}

@Serializable
data class GraphPosition(val x: Float, val y: Float)

@Serializable
data class GraphNodeData(
    val id: String,
    val displayName: String,
    val kind: GraphNodeKind,
    val position: GraphPosition,
    val resonance: ResonanceProfile = ResonanceProfile()
)

@Serializable
data class GraphEdgeData(
    val id: String,
    val sourceNodeId: String,
    val targetNodeId: String,
    val channel: ResonanceChannel,
    val weight: Float = 1f
)

@Serializable
class OldGodGraphAsset(
    private val _nodes: MutableList<GraphNodeData> = mutableListOf(),
    private val _edges: MutableList<GraphEdgeData> = mutableListOf()
) {
    val nodes: List<GraphNodeData> get() = _nodes.toList()
    val edges: List<GraphEdgeData> get() = _edges.toList()

    fun addNode(
        kind: GraphNodeKind,
        displayName: String,
        position: GraphPosition,
        initialResonance: ResonanceProfile = ResonanceProfile(),
        id: String = StableId.newId("node").value
    ): GraphNodeData {
        val node = GraphNodeData(
            id = id,
            displayName = displayName.trim().ifBlank { kind.name },
            kind = kind,
            position = position,
            resonance = initialResonance.clone()
        )
        _nodes.add(node)
        return node
    }

    fun addEdge(
        sourceNodeId: String,
        targetNodeId: String,
        channel: ResonanceChannel,
        weight: Float,
        id: String = StableId.newId("edge").value
    ): GraphEdgeData {
        val edge = GraphEdgeData(
            id = id,
            sourceNodeId = sourceNodeId,
            targetNodeId = targetNodeId,
            channel = channel,
            weight = weight.coerceIn(-10f, 10f)
        )
        _edges.add(edge)
        return edge
    }

    fun removeNode(nodeId: String): Boolean {
        val removed = _nodes.removeAll { it.id == nodeId }
        if (!removed) return false
        _edges.removeAll { it.sourceNodeId == nodeId || it.targetNodeId == nodeId }
        return true
    }

    fun removeEdge(edgeId: String): Boolean = _edges.removeAll { it.id == edgeId }

    fun findNode(nodeId: String): GraphNodeData? = _nodes.find { it.id == nodeId }
}

enum class ValidationSeverity {
    Info,
    Warning,
    Error
}

data class ValidationIssue(
    val severity: ValidationSeverity,
    val code: String,
    val message: String
) {
    override fun toString(): String = "[$severity] $code: $message"
}

object GraphValidator {
    fun validate(graph: OldGodGraphAsset?): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        if (graph == null) {
            issues.add(ValidationIssue(ValidationSeverity.Error, "GRAPH_NULL", "Graph asset is missing."))
            return issues
        }

        val nodeIds = mutableSetOf<String>()
        graph.nodes.forEachIndexed { index, node ->
            if (node.id.isBlank()) {
                issues.add(ValidationIssue(ValidationSeverity.Error, "NODE_ID_EMPTY", "Node index $index has no ID."))
            } else if (!nodeIds.add(node.id)) {
                issues.add(ValidationIssue(ValidationSeverity.Error, "NODE_ID_DUPLICATE", "Duplicate node ID '${node.id}'."))
            }
            if (node.displayName.isBlank()) {
                issues.add(ValidationIssue(ValidationSeverity.Warning, "NODE_NAME_EMPTY", "Node '${node.id}' has no display name."))
            }
        }

        val edgeIds = mutableSetOf<String>()
        graph.edges.forEachIndexed { index, edge ->
            if (edge.id.isBlank() || !edgeIds.add(edge.id)) {
                issues.add(ValidationIssue(ValidationSeverity.Error, "EDGE_ID_INVALID", "Edge index $index has an empty or duplicate ID."))
            }
            if (edge.sourceNodeId !in nodeIds) {
                issues.add(ValidationIssue(ValidationSeverity.Error, "EDGE_SOURCE_MISSING", "Edge '${edge.id}' has no valid source."))
            }
            if (edge.targetNodeId !in nodeIds) {
                issues.add(ValidationIssue(ValidationSeverity.Error, "EDGE_TARGET_MISSING", "Edge '${edge.id}' has no valid target."))
            }
            if (edge.sourceNodeId == edge.targetNodeId) {
                issues.add(ValidationIssue(ValidationSeverity.Warning, "EDGE_SELF_LOOP", "Edge '${edge.id}' is a self-loop."))
            }
        }

        return issues
    }

    fun hasErrors(issues: List<ValidationIssue>): Boolean =
        issues.any { it.severity == ValidationSeverity.Error }
}

class RuntimeGraph(asset: OldGodGraphAsset) {
    private val nodes = linkedMapOf<String, ResonanceProfile>()
    private val edges = mutableListOf<GraphEdgeData>()

    val nodeIds: Set<String> get() = nodes.keys

    init {
        val issues = GraphValidator.validate(asset)
        require(!GraphValidator.hasErrors(issues)) {
            "The graph contains validation errors: ${issues.joinToString()}"
        }
        asset.nodes.forEach { node ->
            nodes[node.id] = node.resonance.clone()
        }
        edges.addAll(asset.edges)
    }

    fun getNodeState(nodeId: String): ResonanceProfile =
        nodes[nodeId] ?: throw NoSuchElementException("Unknown graph node '$nodeId'.")

    fun step(deltaTime: Float) {
        require(deltaTime >= 0f) { "deltaTime cannot be negative" }
        val next = LinkedHashMap<String, ResonanceProfile>(nodes.size)
        for ((id, profile) in nodes) {
            next[id] = profile.clone()
        }

        for (edge in edges) {
            val source = nodes[edge.sourceNodeId]?.get(edge.channel) ?: 0f
            next[edge.targetNodeId]?.add(edge.channel, source * edge.weight * deltaTime)
        }

        for ((id, profile) in next) {
            profile.clamp(-1000f, 1000f)
            nodes[id] = profile
        }
    }
}
