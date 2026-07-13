using System;
using System.Collections.Generic;
using UnityEngine;

namespace OldGods.Core
{
    [CreateAssetMenu(fileName = "OldGodPack", menuName = "Old Gods/Pack Manifest")]
    public sealed class OldGodPackManifest : ScriptableObject
    {
        public string PackId;
        public string DisplayName;
        public string Version = "1.0.0";
        public List<CosmicEntityProfile> Entities = new List<CosmicEntityProfile>();
        public List<RitualDefinition> Rituals = new List<RitualDefinition>();
        public List<CultDefinition> Cults = new List<CultDefinition>();
        public List<MythosEventDefinition> Events = new List<MythosEventDefinition>();
        public List<ManifestationDefinition> Manifestations = new List<ManifestationDefinition>();
        public List<RelicDefinition> Relics = new List<RelicDefinition>();

        private void OnValidate()
        {
            if (string.IsNullOrWhiteSpace(PackId))
                PackId = StableId.New("pack").Value;
            if (string.IsNullOrWhiteSpace(DisplayName))
                DisplayName = name;
        }
    }

    public sealed class PackRegistry : RuntimeService
    {
        private readonly Dictionary<string, OldGodPackManifest> packs = new Dictionary<string, OldGodPackManifest>();

        public override string Name => "Pack Registry";
        public IEnumerable<OldGodPackManifest> Packs => packs.Values;

        public void Register(OldGodPackManifest manifest)
        {
            if (manifest == null)
                throw new ArgumentNullException(nameof(manifest));
            if (string.IsNullOrWhiteSpace(manifest.PackId))
                throw new ArgumentException("Pack manifest has no ID.", nameof(manifest));
            if (packs.ContainsKey(manifest.PackId))
                throw new InvalidOperationException($"Pack '{manifest.PackId}' is already registered.");

            ValidateUniqueContentIds(manifest);
            packs.Add(manifest.PackId, manifest);
        }

        public bool TryGet(string packId, out OldGodPackManifest manifest) => packs.TryGetValue(packId, out manifest);

        private static void ValidateUniqueContentIds(OldGodPackManifest manifest)
        {
            var ids = new HashSet<string>();
            AddIds(manifest.Entities, ids);
            AddIds(manifest.Rituals, ids);
            AddIds(manifest.Cults, ids);
            AddIds(manifest.Events, ids);
            AddIds(manifest.Manifestations, ids);
            AddIds(manifest.Relics, ids);
        }

        private static void AddIds<T>(IReadOnlyList<T> definitions, HashSet<string> ids) where T : IdentifiedDefinition
        {
            for (int i = 0; i < definitions.Count; i++)
            {
                T definition = definitions[i];
                if (definition == null)
                    continue;
                if (string.IsNullOrWhiteSpace(definition.Id) || !ids.Add(definition.Id))
                    throw new InvalidOperationException($"Pack contains an empty or duplicate content ID at index {i}.");
            }
        }

        protected override void OnInitialize() { }
        protected override void OnShutdown() => packs.Clear();
    }
}

