using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    public enum HungerPhase
    {
        Sealed,
        Stirring,
        Devouring,
        Unbound
    }

    [AddComponentMenu("Old Gods/Anthology/Endless Hunger")]
    public sealed class EndlessHungerController : CosmicArchetypeController
    {
        [SerializeField] [Range(0f, 100f)] private float hunger = 10f;
        [SerializeField] [Range(0f, 100f)] private float rage;
        [SerializeField] [Min(0f)] private float hungerPerSecond = 0.5f;
        [SerializeField] [Min(0f)] private float ragePerHunger = 0.2f;

        public HungerPhase Phase { get; private set; }

        public override void TickArchetype(float deltaTime)
        {
            hunger = Mathf.Clamp(hunger + hungerPerSecond * Mathf.Max(0f, deltaTime), 0f, 100f);
            rage = Mathf.Clamp(rage + hungerPerSecond * ragePerHunger * deltaTime, 0f, 100f);

            Phase = hunger >= 90f ? HungerPhase.Unbound
                : hunger >= 60f ? HungerPhase.Devouring
                : hunger >= 25f ? HungerPhase.Stirring
                : HungerPhase.Sealed;

            LocalResonance.Set(ResonanceChannel.Spawn, hunger);
            LocalResonance.Set(ResonanceChannel.Corruption, rage);
        }

        public float Feed(float amount)
        {
            float consumed = Mathf.Clamp(amount, 0f, hunger);
            hunger -= consumed;
            rage = Mathf.Max(0f, rage - consumed * 0.5f);
            return consumed;
        }
    }
}

