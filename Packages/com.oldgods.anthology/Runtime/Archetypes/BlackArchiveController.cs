using System;
using System.Collections.Generic;
using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    public enum KnowledgeAffinity
    {
        History,
        Dreams,
        Stars,
        Biology,
        Geometry,
        Language,
        Time,
        Unknown
    }

    [Serializable]
    public sealed class ArchiveEntity
    {
        public string Name;
        [Range(0f, 1f)] public float Curiosity = 0.5f;
        [Range(0f, 1f)] public float Adaptation = 0.5f;
        [Range(0f, 1f)] public float Stability = 1f;
        [Range(0f, 1f)] public float Intelligence = 0.5f;
        public KnowledgeAffinity Affinity;
        public List<string> Memories = new List<string>();
    }

    [AddComponentMenu("Old Gods/Anthology/Black Archive")]
    public sealed class BlackArchiveController : CosmicArchetypeController
    {
        [SerializeField] private List<ArchiveEntity> entities = new List<ArchiveEntity>();
        [SerializeField] [Min(0.1f)] private float generationInterval = 1f;
        [SerializeField] [Min(1)] private int maximumMemoriesPerEntity = 64;
        [SerializeField] [Range(0f, 1f)] private float containmentStability = 0.15f;

        private float timer;
        public int Generation { get; private set; }

        public event Action<string> ContainmentTriggered;

        public override void TickArchetype(float deltaTime)
        {
            timer += Mathf.Max(0f, deltaTime);
            while (timer >= generationInterval)
            {
                timer -= generationInterval;
                SimulateGeneration();
                if (Contained)
                    return;
            }
        }

        private void SimulateGeneration()
        {
            Generation++;
            float totalKnowledge = 0f;
            for (int i = 0; i < entities.Count; i++)
            {
                ArchiveEntity entity = entities[i];
                if (entity == null)
                    continue;

                entity.Intelligence = Mathf.Clamp01(entity.Intelligence + entity.Curiosity * entity.Adaptation * 0.01f);
                entity.Stability = Mathf.Clamp01(entity.Stability - entity.Intelligence * 0.002f);
                totalKnowledge += entity.Intelligence;

                if (entity.Memories == null)
                    entity.Memories = new List<string>();
                if (entity.Memories.Count < maximumMemoriesPerEntity)
                    entity.Memories.Add($"Generation {Generation}: catalogued {entity.Affinity} pattern");

                if (entity.Stability <= containmentStability)
                {
                    string reason = $"Archive entity '{entity.Name}' crossed the stability boundary.";
                    SetContained(true);
                    ContainmentTriggered?.Invoke(reason);
                    return;
                }
            }

            float average = entities.Count == 0 ? 0f : totalKnowledge / entities.Count;
            LocalResonance.Set(ResonanceChannel.Knowledge, average * 100f);
            LocalResonance.Set(ResonanceChannel.Time, Generation);
        }
    }
}

