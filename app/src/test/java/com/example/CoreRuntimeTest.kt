package com.example

import com.example.anthology.BlackArchiveController
import com.example.anthology.EndlessHungerController
import com.example.anthology.HungerPhase
import com.example.anthology.WhisperingDeepController
import com.example.core.DeterministicScheduler
import com.example.core.EventBus
import com.example.core.GraphNodeKind
import com.example.core.GraphPosition
import com.example.core.GraphValidator
import com.example.core.OldGodGraphAsset
import com.example.core.PersistenceService
import com.example.core.ResonanceChannel
import com.example.core.ResonanceProfile
import com.example.core.SimulationWorld
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreRuntimeTest {

    @Test
    fun resonanceProfile_addAndClone_areIndependent() {
        val profile = ResonanceProfile()
        profile.add(ResonanceChannel.Knowledge, 10f)
        val clone = profile.clone()
        clone.add(ResonanceChannel.Knowledge, 5f)

        assertEquals(10f, profile[ResonanceChannel.Knowledge], 0.001f)
        assertEquals(15f, clone[ResonanceChannel.Knowledge], 0.001f)
    }

    @Test
    fun scheduler_producesDeterministicTickCount() {
        val scheduler = DeterministicScheduler(0.1f)
        scheduler.initialize()
        var ticks = 0
        scheduler.addTickListener { _, _ -> ticks++ }

        scheduler.advance(0.35)

        assertEquals(3, ticks)
        assertEquals(3L, scheduler.tickIndex)
        scheduler.shutdown()
    }

    @Test
    fun eventBus_subscriptionDisposal_stopsDelivery() {
        val bus = EventBus()
        bus.initialize()
        var count = 0
        val subscription = bus.subscribe<Int> { count++ }
        bus.publish(1)
        subscription.dispose()
        bus.publish(2)

        assertEquals(1, count)
        bus.shutdown()
    }

    @Test
    fun graphValidator_findsMissingEdgeTarget() {
        val graph = OldGodGraphAsset()
        val node = graph.addNode(GraphNodeKind.Entity, "Source", GraphPosition(0f, 0f))
        graph.addEdge(node.id, "missing-node", ResonanceChannel.Void, 1f)

        assertTrue(GraphValidator.hasErrors(GraphValidator.validate(graph)))
    }

    @Test
    fun persistence_roundTrip_preservesWorld() {
        val persistence = PersistenceService()
        val world = SimulationWorld(seed = 42, tick = 12)
        world.resonance[ResonanceChannel.Dream] = 17f

        val json = persistence.toJson(persistence.capture(world))
        val restored = persistence.fromJson(json)

        assertEquals(42, restored.world.seed)
        assertEquals(12L, restored.world.tick)
        assertEquals(17f, restored.world.resonance[ResonanceChannel.Dream], 0.001f)
    }

    @Test
    fun anthology_endlessHunger_and_blackArchive_tickDeterministically() {
        val hunger = EndlessHungerController()
        hunger.tickArchetype(10f)
        assertTrue(hunger.phase != HungerPhase.Sealed)
        val fed = hunger.feed(20f)
        assertEquals(20f, fed, 0.001f)

        val archive = BlackArchiveController()
        archive.tickArchetype(2.1f)
        assertEquals(2, archive.generation)

        val deep = WhisperingDeepController()
        deep.tickArchetype(1f)
        assertTrue(deep.npcs.isNotEmpty())
    }
}
