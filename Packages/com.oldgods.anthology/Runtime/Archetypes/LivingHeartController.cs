using System.Collections.Generic;
using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    public enum GrowthState
    {
        Dormant,
        Whispering,
        Awakening,
        Spreading,
        Ascendant
    }

    [AddComponentMenu("Old Gods/Anthology/Living Heart")]
    public sealed class LivingHeartController : CosmicArchetypeController
    {
        [Header("Corruption")]
        [SerializeField] [Range(0f, 1f)] private float corruption;
        [SerializeField] [Min(0f)] private float growthRate = 0.01f;
        [SerializeField] [Range(0f, 1f)] private float instability = 0.25f;

        [Header("Organic Growth")]
        [SerializeField] private GameObject growthPrefab;
        [SerializeField] private Transform growthRoot;
        [SerializeField] [Min(0)] private int maximumGrowths = 25;
        [SerializeField] [Min(0f)] private float spawnRadius = 2f;

        [Header("Visual Pulse")]
        [SerializeField] private Renderer targetRenderer;
        [SerializeField] private Color emissionColor = Color.red;
        [SerializeField] [Min(0f)] private float pulseSpeed = 3f;

        private readonly List<GameObject> spawnedGrowths = new List<GameObject>();
        private MaterialPropertyBlock propertyBlock;

        public GrowthState State { get; private set; }
        public float Corruption => corruption;

        private void Awake()
        {
            propertyBlock = new MaterialPropertyBlock();
            if (targetRenderer == null)
                targetRenderer = GetComponent<Renderer>();
        }

        public override void TickArchetype(float deltaTime)
        {
            corruption = Mathf.Clamp01(corruption + growthRate * Mathf.Max(0f, deltaTime));
            LocalResonance.Set(ResonanceChannel.Corruption, corruption * 100f);
            EvaluateState();
            TrySpawnGrowth(deltaTime);
            UpdatePulse();
        }

        private void EvaluateState()
        {
            State = corruption >= 0.85f ? GrowthState.Ascendant
                : corruption >= 0.6f ? GrowthState.Spreading
                : corruption >= 0.4f ? GrowthState.Awakening
                : corruption >= 0.2f ? GrowthState.Whispering
                : GrowthState.Dormant;
        }

        private void TrySpawnGrowth(float deltaTime)
        {
            if (growthPrefab == null || spawnedGrowths.Count >= maximumGrowths)
                return;
            if (Random.value >= corruption * instability * deltaTime)
                return;

            Vector3 position = transform.position + Random.insideUnitSphere * spawnRadius;
            GameObject growth = Instantiate(growthPrefab, position, Random.rotation, growthRoot);
            growth.transform.localScale *= Random.Range(0.6f, 1.5f);
            spawnedGrowths.Add(growth);
        }

        private void UpdatePulse()
        {
            if (targetRenderer == null)
                return;

            float pulse = Mathf.Sin(Time.time * pulseSpeed) * 0.5f + 0.5f;
            targetRenderer.GetPropertyBlock(propertyBlock);
            propertyBlock.SetColor("_EmissionColor", emissionColor * pulse * corruption * 4f);
            targetRenderer.SetPropertyBlock(propertyBlock);
        }
    }
}

