using UnityEditor;
using UnityEngine;

namespace OldGods.Core.Editor
{
    [CustomEditor(typeof(OldGodGraphAsset))]
    public sealed class OldGodGraphAssetInspector : UnityEditor.Editor
    {
        public override void OnInspectorGUI()
        {
            DrawDefaultInspector();

            var graph = (OldGodGraphAsset)target;
            EditorGUILayout.Space();
            EditorGUILayout.LabelField("Graph Tools", EditorStyles.boldLabel);

            if (GUILayout.Button("Add Entity Node"))
            {
                Undo.RecordObject(graph, "Add Old Gods graph node");
                graph.AddNode(GraphNodeKind.Entity, "New Entity", Vector2.zero);
                EditorUtility.SetDirty(graph);
            }

            if (GUILayout.Button("Validate"))
            {
                var issues = GraphValidator.Validate(graph);
                if (issues.Count == 0)
                    Debug.Log($"[Old Gods] Graph '{graph.name}' passed validation.", graph);
                else
                {
                    for (int i = 0; i < issues.Count; i++)
                        Debug.LogWarning($"[Old Gods] {issues[i]}", graph);
                }
            }
        }
    }
}

