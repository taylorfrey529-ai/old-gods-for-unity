using UnityEngine;

namespace OldGods.Core.Samples
{
    public sealed class BasicResonanceDemo : MonoBehaviour
    {
        [SerializeField] private RuntimeBootstrap bootstrap;
        [SerializeField] private ResonanceChannel channel = ResonanceChannel.Knowledge;
        [SerializeField] private float amount = 10f;

        [ContextMenu("Inject Resonance")]
        public void InjectResonance()
        {
            if (bootstrap == null)
                bootstrap = RuntimeBootstrap.Instance;
            if (bootstrap == null || bootstrap.World == null)
            {
                Debug.LogWarning("Add a RuntimeBootstrap to the scene first.");
                return;
            }

            float value = bootstrap.World.Resonance.Add(channel, amount);
            Debug.Log($"[Old Gods Sample] {channel} resonance is now {value:0.00}.");
        }
    }
}

