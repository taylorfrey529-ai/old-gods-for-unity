using System;
using System.Collections.Generic;

namespace OldGods.Core
{
    [Serializable]
    public sealed class CultState
    {
        public string CultId;
        public float Members;
        public float Exposure;
    }

    [Serializable]
    public sealed class SimulationWorld
    {
        public int Seed = 1;
        public long Tick;
        public ThreatTier Threat;
        public ResonanceProfile Resonance = new ResonanceProfile();
        public List<CultState> Cults = new List<CultState>();
        public List<string> CompletedRitualIds = new List<string>();
        public List<string> TriggeredEventIds = new List<string>();

        public void EnsureCollections()
        {
            if (Resonance == null)
                Resonance = new ResonanceProfile();
            if (Cults == null)
                Cults = new List<CultState>();
            if (CompletedRitualIds == null)
                CompletedRitualIds = new List<string>();
            if (TriggeredEventIds == null)
                TriggeredEventIds = new List<string>();
        }
    }

    public readonly struct SimulationTicked
    {
        public long Tick { get; }
        public ThreatTier Threat { get; }

        public SimulationTicked(long tick, ThreatTier threat)
        {
            Tick = tick;
            Threat = threat;
        }
    }

    public readonly struct RitualResolved
    {
        public string RitualId { get; }
        public bool Succeeded { get; }
        public float Roll { get; }

        public RitualResolved(string ritualId, bool succeeded, float roll)
        {
            RitualId = ritualId;
            Succeeded = succeeded;
            Roll = roll;
        }
    }

    public sealed class SimulationService : RuntimeService
    {
        private readonly DeterministicScheduler scheduler;
        private readonly EventBus eventBus;
        private readonly DiagnosticsService diagnostics;
        private readonly RuntimeGraph graph;

        public override string Name => "Simulation";
        public SimulationWorld World { get; }

        public SimulationService(
            SimulationWorld world,
            DeterministicScheduler scheduler,
            EventBus eventBus,
            DiagnosticsService diagnostics,
            RuntimeGraph graph = null)
        {
            World = world ?? throw new ArgumentNullException(nameof(world));
            this.scheduler = scheduler ?? throw new ArgumentNullException(nameof(scheduler));
            this.eventBus = eventBus ?? throw new ArgumentNullException(nameof(eventBus));
            this.diagnostics = diagnostics ?? throw new ArgumentNullException(nameof(diagnostics));
            this.graph = graph;
        }

        protected override void OnInitialize()
        {
            World.EnsureCollections();
            scheduler.Tick += OnTick;
            diagnostics.Record(DiagnosticLevel.Info, "Simulation", "Simulation initialized.", World.Tick);
        }

        protected override void OnShutdown()
        {
            scheduler.Tick -= OnTick;
        }

        private void OnTick(long tick, float deltaTime)
        {
            World.Tick = tick;
            graph?.Step(deltaTime);
            UpdateCults(deltaTime);
            UpdateThreat();
            eventBus.Publish(new SimulationTicked(World.Tick, World.Threat));
        }

        private void UpdateCults(float deltaTime)
        {
            for (int i = 0; i < World.Cults.Count; i++)
            {
                CultState cult = World.Cults[i];
                cult.Members = Math.Max(0f, cult.Members + 0.05f * deltaTime);
                cult.Exposure = Math.Min(1f, cult.Exposure + cult.Members * 0.0001f * deltaTime);
                World.Resonance.Add(ResonanceChannel.Knowledge, cult.Members * 0.0005f * deltaTime);
            }
        }

        private void UpdateThreat()
        {
            float magnitude = World.Resonance.NormalizedMagnitude();
            ThreatTier next = magnitude >= 0.8f ? ThreatTier.Apocalyptic
                : magnitude >= 0.6f ? ThreatTier.Critical
                : magnitude >= 0.4f ? ThreatTier.Unstable
                : magnitude >= 0.2f ? ThreatTier.Uneasy
                : ThreatTier.Dormant;

            if (next != World.Threat)
            {
                World.Threat = next;
                diagnostics.Record(DiagnosticLevel.Info, "Threat", $"Threat changed to {next}.", World.Tick);
            }
        }
    }
}

