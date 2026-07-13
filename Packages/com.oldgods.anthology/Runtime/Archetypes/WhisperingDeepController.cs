using System;
using System.Collections.Generic;
using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    public enum FictionalNpcDirective
    {
        Observe,
        Guide,
        Stabilize,
        Predict,
        Isolate
    }

    [Serializable]
    public sealed class FictionalNpcState
    {
        public string Id;
        [Range(0f, 1f)] public float Stability = 1f;
        [Range(0f, 1f)] public float Aggression;
        [Range(0f, 1f)] public float Adaptation;
        [Range(0f, 1f)] public float RecursivePressure;
        public FictionalNpcDirective Directive;
    }

    [AddComponentMenu("Old Gods/Anthology/Whispering Deep")]
    public sealed class WhisperingDeepController : CosmicArchetypeController
    {
        [Tooltip("Fictional in-game NPC state only. This system is not for real-person profiling or influence.")]
        [SerializeField] private List<FictionalNpcState> npcs = new List<FictionalNpcState>();
        [SerializeField] [Min(0f)] private float stabilizationPerSecond = 0.05f;
        [SerializeField] [Range(0f, 1f)] private float containmentThreshold = 0.85f;

        public IReadOnlyList<FictionalNpcState> Npcs => npcs;

        public override void TickArchetype(float deltaTime)
        {
            float totalPressure = 0f;
            for (int i = 0; i < npcs.Count; i++)
            {
                FictionalNpcState npc = npcs[i];
                if (npc == null)
                    continue;

                float collapse = PredictCollapseProbability(npc);
                if (collapse >= containmentThreshold)
                {
                    npc.Directive = FictionalNpcDirective.Isolate;
                    npc.RecursivePressure = Mathf.Max(0f, npc.RecursivePressure - stabilizationPerSecond * deltaTime);
                }
                else if (npc.Stability < 0.5f)
                {
                    npc.Directive = FictionalNpcDirective.Stabilize;
                    npc.Stability = Mathf.Clamp01(npc.Stability + stabilizationPerSecond * deltaTime);
                }
                else
                {
                    npc.Directive = FictionalNpcDirective.Observe;
                }

                totalPressure += npc.RecursivePressure;
            }

            float average = npcs.Count == 0 ? 0f : totalPressure / npcs.Count;
            LocalResonance.Set(ResonanceChannel.Void, average * 100f);
            LocalResonance.Set(ResonanceChannel.Fate, average * 50f);
        }

        public static float PredictCollapseProbability(FictionalNpcState npc)
        {
            if (npc == null)
                throw new ArgumentNullException(nameof(npc));
            return Mathf.Clamp01(npc.Aggression * 0.35f + npc.Adaptation * 0.25f + npc.RecursivePressure * 0.4f);
        }
    }
}

