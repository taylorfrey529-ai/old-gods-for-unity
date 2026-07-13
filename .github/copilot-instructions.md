# GitHub Copilot instructions for Old Gods for Unity

Treat this repository as a private, proprietary Unity developer preview. Read the root `AGENTS.md`, `README.md`, and `Docs/IMPLEMENTATION_STATUS.md` before proposing changes.

## Architecture

- `Packages/com.oldgods.core` owns generic runtime behavior: deterministic scheduling, typed events, resonance, graph evaluation, simulation contracts, rituals, packs, persistence, diagnostics, and editor validation.
- `Packages/com.oldgods.anthology` owns optional content and archetype-specific controllers. It may depend on Core; Core must never depend on Anthology.
- Runtime namespaces are limited to `OldGods.Core` and `OldGods.Anthology`.
- Runtime assemblies must never reference `UnityEditor`.
- Files under `Docs/SourceExtracts/` are immutable provenance, not compilable source and not distributable product content.

## Coding rules

- Target the C# language/runtime supported by Unity 2022.3 LTS unless the owner approves a new minimum.
- Prefer deterministic, data-driven systems and explicit dependencies.
- Avoid frame-rate-dependent simulation; use `DeterministicScheduler` for simulation time.
- Use Unity-serializable fields and collections for persisted data.
- Keep public APIs documented and avoid unrelated refactors.
- Add or update NUnit tests for behavior changes.
- Never add credentials, tokens, private keys, personal data, generated secrets, or environment-specific paths.
- Never introduce real-person profiling, coercion, persuasion, or claims of consciousness/system control.
- Do not place third-party franchise names in shipping package metadata, namespaces, types, public samples, or marketing copy.

## Validation

Run this after structural or source changes:

```bash
node Tools/validate-repository.mjs
```

When Unity is available, also compile every assembly and run the Edit Mode tests. Do not claim Unity validation when only the static validator ran.

## Authority boundary

Copilot may suggest code, tests, and documentation. Taylor James Frey retains final authority over licensing, intellectual property, security settings, pricing, supported Unity versions, releases, and publication.

