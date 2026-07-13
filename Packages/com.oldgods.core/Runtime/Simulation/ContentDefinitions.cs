using System;
using System.Collections.Generic;
using UnityEngine;

namespace OldGods.Core
{
    public enum ThreatTier
    {
        Dormant,
        Uneasy,
        Unstable,
        Critical,
        Apocalyptic
    }

    [Serializable]
    public sealed class ResonanceCost
    {
        public ResonanceChannel Channel;
        [Min(0f)] public float Amount;
    }

    [Serializable]
    public sealed class ResonanceChange
    {
        public ResonanceChannel Channel;
        public float Amount;
    }

    public abstract class IdentifiedDefinition : ScriptableObject
    {
        [SerializeField] private string id;
        [SerializeField] private string displayName;
        [TextArea] [SerializeField] private string description;

        public string Id => id;
        public string DisplayName => displayName;
        public string Description => description;

        protected virtual string IdPrefix => "content";

        protected virtual void OnValidate()
        {
            if (string.IsNullOrWhiteSpace(id))
                id = StableId.New(IdPrefix).Value;
            if (string.IsNullOrWhiteSpace(displayName))
                displayName = name;
        }
    }

    [CreateAssetMenu(fileName = "CosmicEntity", menuName = "Old Gods/Entity Profile")]
    public sealed class CosmicEntityProfile : IdentifiedDefinition
    {
        public ResonanceProfile InitialResonance = new ResonanceProfile();
        [Min(0f)] public float ManifestationThreshold = 75f;
        protected override string IdPrefix => "entity";
    }

    [CreateAssetMenu(fileName = "Ritual", menuName = "Old Gods/Ritual")]
    public sealed class RitualDefinition : IdentifiedDefinition
    {
        public List<ResonanceCost> Costs = new List<ResonanceCost>();
        public List<ResonanceChange> SuccessChanges = new List<ResonanceChange>();
        [Range(0f, 1f)] public float BaseSuccessChance = 0.75f;
        public bool OneTimeOnly;
        protected override string IdPrefix => "ritual";
    }

    [CreateAssetMenu(fileName = "Cult", menuName = "Old Gods/Cult")]
    public sealed class CultDefinition : IdentifiedDefinition
    {
        [Min(0f)] public float GrowthPerTick = 0.1f;
        [Range(0f, 1f)] public float ExposurePerMember = 0.01f;
        public ResonanceChannel FavoredChannel = ResonanceChannel.Knowledge;
        protected override string IdPrefix => "cult";
    }

    [CreateAssetMenu(fileName = "MythosEvent", menuName = "Old Gods/Event")]
    public sealed class MythosEventDefinition : IdentifiedDefinition
    {
        public List<ResonanceChange> Changes = new List<ResonanceChange>();
        public ThreatTier MinimumThreat;
        public bool OneTimeOnly;
        protected override string IdPrefix => "event";
    }

    [CreateAssetMenu(fileName = "Manifestation", menuName = "Old Gods/Manifestation")]
    public sealed class ManifestationDefinition : IdentifiedDefinition
    {
        public ResonanceChannel TriggerChannel = ResonanceChannel.Void;
        [Min(0f)] public float Threshold = 75f;
        public GameObject Prefab;
        protected override string IdPrefix => "manifestation";
    }

    [CreateAssetMenu(fileName = "Relic", menuName = "Old Gods/Relic")]
    public sealed class RelicDefinition : IdentifiedDefinition
    {
        public List<ResonanceChange> PassiveChanges = new List<ResonanceChange>();
        protected override string IdPrefix => "relic";
    }
}

