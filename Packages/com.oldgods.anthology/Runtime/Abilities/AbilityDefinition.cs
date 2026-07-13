using System;
using System.Collections.Generic;
using OldGods.Core;
using UnityEngine;

namespace OldGods.Anthology
{
    public enum AbilityDelivery
    {
        Self,
        Target,
        Radius,
        World
    }

    [Serializable]
    public sealed class AbilityEffect
    {
        public ResonanceChannel Channel;
        public float Amount;
    }

    [CreateAssetMenu(fileName = "CosmicAbility", menuName = "Old Gods/Anthology/Ability")]
    public sealed class AbilityDefinition : ScriptableObject
    {
        public string Id;
        public string DisplayName;
        [TextArea] public string Description;
        public AbilityDelivery Delivery;
        [Min(0f)] public float CooldownSeconds = 1f;
        public List<AbilityEffect> Effects = new List<AbilityEffect>();

        private void OnValidate()
        {
            if (string.IsNullOrWhiteSpace(Id))
                Id = StableId.New("ability").Value;
            if (string.IsNullOrWhiteSpace(DisplayName))
                DisplayName = name;
        }
    }

    public sealed class AbilityRuntime
    {
        private readonly Dictionary<string, float> nextReadyTimes = new Dictionary<string, float>();

        public bool IsReady(AbilityDefinition ability, float currentTime)
        {
            if (ability == null)
                return false;
            return !nextReadyTimes.TryGetValue(ability.Id, out float readyAt) || currentTime >= readyAt;
        }

        public bool TryExecute(AbilityDefinition ability, ResonanceProfile target, float currentTime)
        {
            if (ability == null || target == null || !IsReady(ability, currentTime))
                return false;

            for (int i = 0; i < ability.Effects.Count; i++)
            {
                AbilityEffect effect = ability.Effects[i];
                if (effect != null)
                    target.Add(effect.Channel, effect.Amount);
            }

            nextReadyTimes[ability.Id] = currentTime + ability.CooldownSeconds;
            return true;
        }
    }
}

