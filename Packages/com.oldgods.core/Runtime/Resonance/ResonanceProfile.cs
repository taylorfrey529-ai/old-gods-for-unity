using System;
using System.Collections.Generic;
using UnityEngine;

namespace OldGods.Core
{
    public enum ResonanceChannel
    {
        Madness,
        Knowledge,
        Corruption,
        Dream,
        Void,
        Gate,
        Fate,
        Spawn,
        Ocean,
        Time
    }

    [Serializable]
    public struct ResonanceValue
    {
        public ResonanceChannel Channel;
        public float Value;

        public ResonanceValue(ResonanceChannel channel, float value)
        {
            Channel = channel;
            Value = value;
        }
    }

    [Serializable]
    public sealed class ResonanceProfile
    {
        [SerializeField] private List<ResonanceValue> values = new List<ResonanceValue>();

        public IReadOnlyList<ResonanceValue> Values
        {
            get
            {
                EnsureList();
                return values;
            }
        }

        public float this[ResonanceChannel channel]
        {
            get => Get(channel);
            set => Set(channel, value);
        }

        public float Get(ResonanceChannel channel)
        {
            EnsureList();
            int index = FindIndex(channel);
            return index >= 0 ? values[index].Value : 0f;
        }

        public void Set(ResonanceChannel channel, float value)
        {
            EnsureList();
            int index = FindIndex(channel);
            var item = new ResonanceValue(channel, value);
            if (index >= 0)
                values[index] = item;
            else
                values.Add(item);
        }

        public float Add(ResonanceChannel channel, float delta)
        {
            float next = Get(channel) + delta;
            Set(channel, next);
            return next;
        }

        public void Clamp(float minimum, float maximum)
        {
            EnsureList();
            for (int i = 0; i < values.Count; i++)
            {
                ResonanceValue value = values[i];
                value.Value = Mathf.Clamp(value.Value, minimum, maximum);
                values[i] = value;
            }
        }

        public float NormalizedMagnitude(float expectedMaximum = 100f)
        {
            if (expectedMaximum <= 0f)
                throw new ArgumentOutOfRangeException(nameof(expectedMaximum));

            float sum = 0f;
            Array channels = Enum.GetValues(typeof(ResonanceChannel));
            foreach (ResonanceChannel channel in channels)
            {
                float normalized = Mathf.Clamp01(Get(channel) / expectedMaximum);
                sum += normalized * normalized;
            }

            return Mathf.Sqrt(sum / channels.Length);
        }

        public ResonanceProfile Clone()
        {
            var clone = new ResonanceProfile();
            EnsureList();
            for (int i = 0; i < values.Count; i++)
                clone.values.Add(values[i]);
            return clone;
        }

        private int FindIndex(ResonanceChannel channel)
        {
            for (int i = 0; i < values.Count; i++)
            {
                if (values[i].Channel == channel)
                    return i;
            }

            return -1;
        }

        private void EnsureList()
        {
            if (values == null)
                values = new List<ResonanceValue>();
        }
    }
}

