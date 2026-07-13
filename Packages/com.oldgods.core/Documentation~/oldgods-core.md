# Old Gods Core

The core package owns runtime behavior. Expansion packages own content and archetype-specific controllers.

## Runtime order

1. `RuntimeBootstrap` creates the service registry and world.
2. Diagnostics, event bus, scheduler, pack registry, persistence, rituals, and simulation initialize in dependency order.
3. `DeterministicScheduler` emits fixed ticks independent of frame rate.
4. `SimulationService` advances graph propagation, cult state, and threat tiers.
5. `PersistenceService` captures JSON snapshots and an append-only journal.

## Authoring flow

1. Create an `OldGodGraphAsset`.
2. Create entity, ritual, cult, event, manifestation, and relic definitions.
3. Group definitions in an `OldGodPackManifest`.
4. Validate through **Old Gods → Validation**.
5. Add `RuntimeBootstrap` to a scene and assign the graph.

The runtime assembly contains no `UnityEditor` reference.

