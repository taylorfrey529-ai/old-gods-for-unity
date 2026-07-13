using System;
using System.Collections.Generic;
using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    [Serializable]
    public sealed class DreamerState
    {
        public string Name;
        [Range(0f, 100f)] public float Clarity = 100f;
        [Range(0f, 100f)] public float Nightmare;
        [Range(0f, 100f)] public float Resistance = 50f;
        public bool IsOverwhelmed => Clarity <= 0f || Nightmare >= 100f;
    }

    [AddComponentMenu("Old Gods/Anthology/Dreaming Prison")]
    public sealed class DreamingPrisonController : CosmicArchetypeController
    {
        [SerializeField] private List<DreamerState> dreamers = new List<DreamerState>();
        [SerializeField] [Range(0f, 1000f)] private float worldNightmare;
        [SerializeField] [Min(0f)] private float nightmareGrowthPerSecond = 0.25f;
        [SerializeField] private List<string> whispers = new List<string>
        {
            "The walls remember.",
            "Silence is listening.",
            "A door waits behind the dream."
        };

        public event Action<DreamerState, string> Whispered;

        public override void TickArchetype(float deltaTime)
        {
            worldNightmare = Mathf.Clamp(worldNightmare + nightmareGrowthPerSecond * deltaTime, 0f, 1000f);
            LocalResonance.Set(ResonanceChannel.Dream, worldNightmare * 0.1f);

            for (int i = 0; i < dreamers.Count; i++)
            {
                DreamerState dreamer = dreamers[i];
                if (dreamer == null || dreamer.IsOverwhelmed)
                    continue;

                float pulse = UnityEngine.Random.Range(0.1f, 1.5f);
                pulse *= 1f + worldNightmare / 500f;
                pulse *= Mathf.Clamp01(1f - dreamer.Resistance / 100f);
                dreamer.Nightmare = Mathf.Clamp(dreamer.Nightmare + pulse * deltaTime, 0f, 100f);
                dreamer.Clarity = Mathf.Clamp(dreamer.Clarity - pulse * 0.5f * deltaTime, 0f, 100f);

                float chance = dreamer.Nightmare / 100f * deltaTime;
                if (whispers.Count > 0 && UnityEngine.Random.value < chance)
                {
                    string line = whispers[UnityEngine.Random.Range(0, whispers.Count)];
                    Whispered?.Invoke(dreamer, line);
                }
            }
        }

        public void RegisterDreamer(DreamerState dreamer)
        {
            if (dreamer != null && !dreamers.Contains(dreamer))
                dreamers.Add(dreamer);
        }
    }
}

