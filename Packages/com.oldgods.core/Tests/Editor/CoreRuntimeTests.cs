using NUnit.Framework;
using UnityEngine;

namespace OldGods.Core.Tests
{
    public sealed class CoreRuntimeTests
    {
        [Test]
        public void ResonanceProfile_AddAndClone_AreIndependent()
        {
            var profile = new ResonanceProfile();
            profile.Add(ResonanceChannel.Knowledge, 10f);
            ResonanceProfile clone = profile.Clone();
            clone.Add(ResonanceChannel.Knowledge, 5f);

            Assert.That(profile.Get(ResonanceChannel.Knowledge), Is.EqualTo(10f));
            Assert.That(clone.Get(ResonanceChannel.Knowledge), Is.EqualTo(15f));
        }

        [Test]
        public void Scheduler_ProducesDeterministicTickCount()
        {
            var scheduler = new DeterministicScheduler(0.1f);
            scheduler.Initialize();
            int ticks = 0;
            scheduler.Tick += (_, __) => ticks++;

            scheduler.Advance(0.35d);

            Assert.That(ticks, Is.EqualTo(3));
            Assert.That(scheduler.TickIndex, Is.EqualTo(3));
            scheduler.Shutdown();
        }

        [Test]
        public void EventBus_SubscriptionDisposal_StopsDelivery()
        {
            var bus = new EventBus();
            bus.Initialize();
            int count = 0;
            var subscription = bus.Subscribe<int>(_ => count++);
            bus.Publish(1);
            subscription.Dispose();
            bus.Publish(2);

            Assert.That(count, Is.EqualTo(1));
            bus.Shutdown();
        }

        [Test]
        public void GraphValidator_FindsMissingEdgeTarget()
        {
            var graph = ScriptableObject.CreateInstance<OldGodGraphAsset>();
            GraphNodeData node = graph.AddNode(GraphNodeKind.Entity, "Source", Vector2.zero);
            graph.AddEdge(node.Id, "missing-node", ResonanceChannel.Void, 1f);

            Assert.That(GraphValidator.HasErrors(GraphValidator.Validate(graph)), Is.True);
            Object.DestroyImmediate(graph);
        }

        [Test]
        public void Persistence_RoundTrip_PreservesWorld()
        {
            var persistence = new PersistenceService();
            var world = new SimulationWorld { Seed = 42, Tick = 12 };
            world.Resonance.Set(ResonanceChannel.Dream, 17f);

            string json = persistence.ToJson(persistence.Capture(world));
            SimulationSnapshot restored = persistence.FromJson(json);

            Assert.That(restored.World.Seed, Is.EqualTo(42));
            Assert.That(restored.World.Tick, Is.EqualTo(12));
            Assert.That(restored.World.Resonance.Get(ResonanceChannel.Dream), Is.EqualTo(17f));
        }
    }
}

