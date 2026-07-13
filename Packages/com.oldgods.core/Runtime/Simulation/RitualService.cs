using System;

namespace OldGods.Core
{
    public sealed class RitualService : RuntimeService
    {
        private readonly SimulationWorld world;
        private readonly EventBus eventBus;
        private readonly DiagnosticsService diagnostics;

        public override string Name => "Rituals";

        public RitualService(SimulationWorld world, EventBus eventBus, DiagnosticsService diagnostics)
        {
            this.world = world ?? throw new ArgumentNullException(nameof(world));
            this.eventBus = eventBus ?? throw new ArgumentNullException(nameof(eventBus));
            this.diagnostics = diagnostics ?? throw new ArgumentNullException(nameof(diagnostics));
        }

        public bool CanExecute(RitualDefinition ritual, out string reason)
        {
            if (ritual == null)
            {
                reason = "Ritual is missing.";
                return false;
            }

            world.EnsureCollections();
            if (ritual.OneTimeOnly && world.CompletedRitualIds.Contains(ritual.Id))
            {
                reason = "This one-time ritual has already completed.";
                return false;
            }

            for (int i = 0; i < ritual.Costs.Count; i++)
            {
                ResonanceCost cost = ritual.Costs[i];
                if (cost != null && world.Resonance.Get(cost.Channel) < cost.Amount)
                {
                    reason = $"Insufficient {cost.Channel} resonance.";
                    return false;
                }
            }

            reason = string.Empty;
            return true;
        }

        public RitualResolved Execute(RitualDefinition ritual)
        {
            if (!CanExecute(ritual, out string reason))
                throw new InvalidOperationException(reason);

            for (int i = 0; i < ritual.Costs.Count; i++)
            {
                ResonanceCost cost = ritual.Costs[i];
                if (cost != null)
                    world.Resonance.Add(cost.Channel, -cost.Amount);
            }

            int seed = world.Seed ^ StableHash.Fnv1A(ritual.Id) ^ unchecked((int)world.Tick);
            var random = new Random(seed);
            float roll = (float)random.NextDouble();
            bool succeeded = roll <= ritual.BaseSuccessChance;

            if (succeeded)
            {
                for (int i = 0; i < ritual.SuccessChanges.Count; i++)
                {
                    ResonanceChange change = ritual.SuccessChanges[i];
                    if (change != null)
                        world.Resonance.Add(change.Channel, change.Amount);
                }

                if (!world.CompletedRitualIds.Contains(ritual.Id))
                    world.CompletedRitualIds.Add(ritual.Id);
            }

            var result = new RitualResolved(ritual.Id, succeeded, roll);
            eventBus.Publish(result);
            diagnostics.Record(succeeded ? DiagnosticLevel.Info : DiagnosticLevel.Warning, "Ritual", $"{ritual.DisplayName}: {(succeeded ? "success" : "failure")}", world.Tick);
            return result;
        }

        protected override void OnInitialize() => world.EnsureCollections();
        protected override void OnShutdown() { }
    }
}

