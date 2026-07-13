using System;
using UnityEngine;

namespace OldGods.Core
{
    [Serializable]
    public struct StableId : IEquatable<StableId>
    {
        [SerializeField] private string value;

        public string Value => value ?? string.Empty;
        public bool IsEmpty => string.IsNullOrWhiteSpace(value);

        public StableId(string value)
        {
            if (string.IsNullOrWhiteSpace(value))
                throw new ArgumentException("A stable ID cannot be empty.", nameof(value));

            this.value = value.Trim();
        }

        public static StableId New(string prefix = "id")
        {
            return new StableId($"{prefix}-{Guid.NewGuid():N}");
        }

        public bool Equals(StableId other) => string.Equals(Value, other.Value, StringComparison.Ordinal);
        public override bool Equals(object obj) => obj is StableId other && Equals(other);
        public override int GetHashCode() => StringComparer.Ordinal.GetHashCode(Value);
        public override string ToString() => Value;

        public static bool operator ==(StableId left, StableId right) => left.Equals(right);
        public static bool operator !=(StableId left, StableId right) => !left.Equals(right);
    }

    internal static class StableHash
    {
        public static int Fnv1A(string value)
        {
            unchecked
            {
                uint hash = 2166136261;
                string source = value ?? string.Empty;
                for (int i = 0; i < source.Length; i++)
                {
                    hash ^= source[i];
                    hash *= 16777619;
                }

                return (int)hash;
            }
        }
    }
}

