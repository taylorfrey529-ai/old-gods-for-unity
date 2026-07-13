using System;
using System.Collections.Generic;
using UnityEngine;

namespace OldGods.Core
{
    public enum GraphNodeKind
    {
        Entity,
        Cult,
        Ritual,
        Event,
        Manifestation,
        Gate,
        Relic,
        Apocalypse
    }

    [Serializable]
    public sealed class GraphNodeData
    {
        public string Id;
        public string DisplayName;
        public GraphNodeKind Kind;
        public Vector2 EditorPosition;
        public ResonanceProfile Resonance = new ResonanceProfile();
    }

    [Serializable]
    public sealed class GraphEdgeData
    {
        public string Id;
        public string SourceNodeId;
        public string TargetNodeId;
        public ResonanceChannel Channel;
        [Range(-10f, 10f)] public float Weight = 1f;
    }

    [CreateAssetMenu(fileName = "OldGodGraph", menuName = "Old Gods/Graph")]
    public sealed class OldGodGraphAsset : ScriptableObject
    {
        [SerializeField] private List<GraphNodeData> nodes = new List<GraphNodeData>();
        [SerializeField] private List<GraphEdgeData> edges = new List<GraphEdgeData>();

        public IReadOnlyList<GraphNodeData> Nodes => nodes;
        public IReadOnlyList<GraphEdgeData> Edges => edges;

        public GraphNodeData AddNode(GraphNodeKind kind, string displayName, Vector2 position)
        {
            var node = new GraphNodeData
            {
                Id = StableId.New("node").Value,
                DisplayName = string.IsNullOrWhiteSpace(displayName) ? kind.ToString() : displayName.Trim(),
                Kind = kind,
                EditorPosition = position,
                Resonance = new ResonanceProfile()
            };
            nodes.Add(node);
            return node;
        }

        public GraphEdgeData AddEdge(string sourceNodeId, string targetNodeId, ResonanceChannel channel, float weight)
        {
            var edge = new GraphEdgeData
            {
                Id = StableId.New("edge").Value,
                SourceNodeId = sourceNodeId,
                TargetNodeId = targetNodeId,
                Channel = channel,
                Weight = weight
            };
            edges.Add(edge);
            return edge;
        }

        public bool RemoveNode(string nodeId)
        {
            int removed = nodes.RemoveAll(node => node != null && node.Id == nodeId);
            if (removed == 0)
                return false;

            edges.RemoveAll(edge => edge != null && (edge.SourceNodeId == nodeId || edge.TargetNodeId == nodeId));
            return true;
        }

        public bool RemoveEdge(string edgeId)
        {
            return edges.RemoveAll(edge => edge != null && edge.Id == edgeId) > 0;
        }

        public bool TryGetNode(string nodeId, out GraphNodeData node)
        {
            node = nodes.Find(candidate => candidate != null && candidate.Id == nodeId);
            return node != null;
        }

        private void OnValidate()
        {
            if (nodes == null)
                nodes = new List<GraphNodeData>();
            if (edges == null)
                edges = new List<GraphEdgeData>();

            for (int i = 0; i < nodes.Count; i++)
            {
                if (nodes[i] == null)
                    continue;
                if (string.IsNullOrWhiteSpace(nodes[i].Id))
                    nodes[i].Id = StableId.New("node").Value;
                if (nodes[i].Resonance == null)
                    nodes[i].Resonance = new ResonanceProfile();
            }

            for (int i = 0; i < edges.Count; i++)
            {
                if (edges[i] != null && string.IsNullOrWhiteSpace(edges[i].Id))
                    edges[i].Id = StableId.New("edge").Value;
            }
        }
    }
}

