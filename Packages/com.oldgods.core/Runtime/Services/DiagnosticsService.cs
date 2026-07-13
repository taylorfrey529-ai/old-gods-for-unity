using System;
using System.Collections.Generic;
using UnityEngine;

namespace OldGods.Core
{
    public enum DiagnosticLevel
    {
        Info,
        Warning,
        Error
    }

    [Serializable]
    public sealed class DiagnosticEntry
    {
        public DiagnosticLevel Level;
        public string Channel;
        public string Message;
        public long Tick;
    }

    public sealed class DiagnosticsService : RuntimeService
    {
        private readonly List<DiagnosticEntry> entries = new List<DiagnosticEntry>();
        private readonly int capacity;

        public override string Name => "Diagnostics";
        public IReadOnlyList<DiagnosticEntry> Entries => entries;

        public DiagnosticsService(int capacity = 256)
        {
            this.capacity = Mathf.Max(16, capacity);
        }

        public void Record(DiagnosticLevel level, string channel, string message, long tick = 0)
        {
            if (entries.Count >= capacity)
                entries.RemoveAt(0);

            entries.Add(new DiagnosticEntry
            {
                Level = level,
                Channel = string.IsNullOrWhiteSpace(channel) ? "General" : channel,
                Message = message ?? string.Empty,
                Tick = tick
            });
        }

        protected override void OnInitialize() => Record(DiagnosticLevel.Info, "Runtime", "Diagnostics initialized.");
        protected override void OnShutdown() => entries.Clear();
    }
}

