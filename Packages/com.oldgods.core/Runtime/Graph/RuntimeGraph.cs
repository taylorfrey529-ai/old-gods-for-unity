using System;
using System.Collections.Generic;

namespace OldGods.Core
{
    public sealed class RuntimeGraph
    {
        private readonly Dictionary<string, ResonanceProfile> nodes = new Dictionary<string, ResonanceProfile>();
        private readonly List<GraphEdgeData> edges = new List<GraphEdgeData>();

        public IEnumerable<string> NodeIds => nodes.Keys;

        public RuntimeGraph(OldGodGraphAsset asset)
        {
            if (asset == null)
                throw new ArgumentNullException(nameof(asset));

            List<ValidationIssue> issues = GraphValidator.Validate(asset);
            if (GraphValidator.HasErrors(issues))
                throw new ArgumentException("The graph contains validation errors.", nameof(asset));

            for (int i = 0; i < asset.Nodes.Count; i++)
            {
                GraphNodeData node = asset.Nodes[i];
                nodes.Add(node.Id, node.Resonance?.Clone() ?? new ResonanceProfile());
            }

            for (int i = 0; i < asset.Edges.Count; i++)
                edges.Add(asset.Edges[i]);
        }

        public ResonanceProfile GetNodeState(string nodeId)
        {
            if (!nodes.TryGetValue(nodeId, out ResonanceProfile profile))
                throw new KeyNotFoundException($"Unknown graph node '{nodeId}'.");
            return profile;
        }

        public void Step(float deltaTime)
        {
            if (deltaTime < 0f)
                throw new ArgumentOutOfRangeException(nameof(deltaTime));

            var next = new Dictionary<string, ResonanceProfile>(nodes.Count);
            foreach (KeyValuePair<string, ResonanceProfile> pair in nodes)
                next.Add(pair.Key, pair.Value.Clone());

            for (int i = 0; i < edges.Count; i++)
            {
                GraphEdgeData edge = edges[i];
                float source = nodes[edge.SourceNodeId].Get(edge.Channel);
                next[edge.TargetNodeId].Add(edge.Channel, source * edge.Weight * deltaTime);
            }

            foreach (KeyValuePair<string, ResonanceProfile> pair in next)
            {
                pair.Value.Clamp(-1000f, 1000f);
                nodes[pair.Key] = pair.Value;
            }
        }
    }
}

