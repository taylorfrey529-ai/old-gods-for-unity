using System.Collections.Generic;

namespace OldGods.Core
{
    public enum ValidationSeverity
    {
        Info,
        Warning,
        Error
    }

    public readonly struct ValidationIssue
    {
        public ValidationSeverity Severity { get; }
        public string Code { get; }
        public string Message { get; }

        public ValidationIssue(ValidationSeverity severity, string code, string message)
        {
            Severity = severity;
            Code = code;
            Message = message;
        }

        public override string ToString() => $"[{Severity}] {Code}: {Message}";
    }

    public static class GraphValidator
    {
        public static List<ValidationIssue> Validate(OldGodGraphAsset graph)
        {
            var issues = new List<ValidationIssue>();
            if (graph == null)
            {
                issues.Add(new ValidationIssue(ValidationSeverity.Error, "GRAPH_NULL", "Graph asset is missing."));
                return issues;
            }

            var nodeIds = new HashSet<string>();
            for (int i = 0; i < graph.Nodes.Count; i++)
            {
                GraphNodeData node = graph.Nodes[i];
                if (node == null)
                {
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "NODE_NULL", $"Node index {i} is null."));
                    continue;
                }

                if (string.IsNullOrWhiteSpace(node.Id))
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "NODE_ID_EMPTY", $"Node index {i} has no ID."));
                else if (!nodeIds.Add(node.Id))
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "NODE_ID_DUPLICATE", $"Duplicate node ID '{node.Id}'."));

                if (string.IsNullOrWhiteSpace(node.DisplayName))
                    issues.Add(new ValidationIssue(ValidationSeverity.Warning, "NODE_NAME_EMPTY", $"Node '{node.Id}' has no display name."));
            }

            var edgeIds = new HashSet<string>();
            for (int i = 0; i < graph.Edges.Count; i++)
            {
                GraphEdgeData edge = graph.Edges[i];
                if (edge == null)
                {
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "EDGE_NULL", $"Edge index {i} is null."));
                    continue;
                }

                if (string.IsNullOrWhiteSpace(edge.Id) || !edgeIds.Add(edge.Id))
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "EDGE_ID_INVALID", $"Edge index {i} has an empty or duplicate ID."));
                if (!nodeIds.Contains(edge.SourceNodeId))
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "EDGE_SOURCE_MISSING", $"Edge '{edge.Id}' has no valid source."));
                if (!nodeIds.Contains(edge.TargetNodeId))
                    issues.Add(new ValidationIssue(ValidationSeverity.Error, "EDGE_TARGET_MISSING", $"Edge '{edge.Id}' has no valid target."));
                if (edge.SourceNodeId == edge.TargetNodeId)
                    issues.Add(new ValidationIssue(ValidationSeverity.Warning, "EDGE_SELF_LOOP", $"Edge '{edge.Id}' is a self-loop."));
            }

            return issues;
        }

        public static bool HasErrors(IReadOnlyList<ValidationIssue> issues)
        {
            for (int i = 0; i < issues.Count; i++)
            {
                if (issues[i].Severity == ValidationSeverity.Error)
                    return true;
            }
            return false;
        }
    }
}

