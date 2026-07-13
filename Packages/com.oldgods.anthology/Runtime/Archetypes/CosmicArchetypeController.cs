using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    public abstract class CosmicArchetypeController : MonoBehaviour
    {
        [SerializeField] private ResonanceProfile localResonance = new ResonanceProfile();
        [SerializeField] private bool autoTick = true;

        public ResonanceProfile LocalResonance => localResonance;
        public bool Contained { get; private set; }

        protected virtual void Update()
        {
            if (autoTick && !Contained)
                TickArchetype(Time.deltaTime);
        }

        public void SetContained(bool contained)
        {
            Contained = contained;
            OnContainmentChanged(contained);
        }

        public abstract void TickArchetype(float deltaTime);

        protected virtual void OnContainmentChanged(bool contained) { }
    }
}

