using System.Collections.Generic;
using UnityEditor;
using UnityEngine;

namespace OldGods.Core.Editor
{
    public sealed class OldGodValidationWindow : EditorWindow
    {
        private Vector2 scroll;
        private readonly List<string> results = new List<string>();

        [MenuItem("Old Gods/Validation")]
        public static void Open()
        {
            GetWindow<OldGodValidationWindow>("Old Gods Validation");
        }

        private void OnGUI()
        {
            EditorGUILayout.LabelField("Installed Content Validation", EditorStyles.boldLabel);
            EditorGUILayout.HelpBox("Scans graph and pack assets for structural errors. Run Unity Test Runner separately for behavioral tests.", MessageType.Info);

            if (GUILayout.Button("Validate Project"))
                ValidateProject();

            scroll = EditorGUILayout.BeginScrollView(scroll);
            for (int i = 0; i < results.Count; i++)
                EditorGUILayout.SelectableLabel(results[i], EditorStyles.wordWrappedLabel, GUILayout.MinHeight(34f));
            EditorGUILayout.EndScrollView();
        }

        private void ValidateProject()
        {
            results.Clear();
            ValidateGraphs();
            ValidatePacks();
            if (results.Count == 0)
                results.Add("PASS: No graph or pack assets were found with validation errors.");
        }

        private void ValidateGraphs()
        {
            string[] guids = AssetDatabase.FindAssets("t:OldGodGraphAsset");
            for (int i = 0; i < guids.Length; i++)
            {
                string path = AssetDatabase.GUIDToAssetPath(guids[i]);
                OldGodGraphAsset graph = AssetDatabase.LoadAssetAtPath<OldGodGraphAsset>(path);
                List<ValidationIssue> issues = GraphValidator.Validate(graph);
                if (issues.Count == 0)
                    results.Add($"PASS graph: {path}");
                else
                {
                    for (int issueIndex = 0; issueIndex < issues.Count; issueIndex++)
                        results.Add($"{path} — {issues[issueIndex]}");
                }
            }
        }

        private void ValidatePacks()
        {
            string[] guids = AssetDatabase.FindAssets("t:OldGodPackManifest");
            var registry = new PackRegistry();
            registry.Initialize();
            for (int i = 0; i < guids.Length; i++)
            {
                string path = AssetDatabase.GUIDToAssetPath(guids[i]);
                OldGodPackManifest pack = AssetDatabase.LoadAssetAtPath<OldGodPackManifest>(path);
                try
                {
                    registry.Register(pack);
                    results.Add($"PASS pack: {path}");
                }
                catch (System.Exception exception)
                {
                    results.Add($"ERROR pack: {path} — {exception.Message}");
                }
            }
            registry.Shutdown();
        }
    }
}

