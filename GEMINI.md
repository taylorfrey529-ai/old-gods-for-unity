# Gemini CLI Instructions - Old Gods for Unity

Before proposing or making changes, read `AGENTS.md`, `README.md`, `.github/copilot-instructions.md`, and `Docs/IMPLEMENTATION_STATUS.md`. Follow those documents and the G0/G1-approved architecture as the repository's source of truth.

## Target Engine and Package Boundaries

- **Target Engine:** Unity 6.0 LTS and Unity 6.3 LTS as a dual-tested baseline. Do not introduce Unity 2022.3-only workarounds or obsolete Unity APIs.
- **Core (`Packages/com.oldgods.core`):** Keep 100% pipeline-agnostic and deterministic under `OldGods.Core`. Never reference `UnityEditor`, `UnityEngine.Rendering.Universal`, `UnityEngine.Rendering.HighDefinition`, `com.oldgods.anthology`, or deity packs from Core runtime code.
- **Render Adapters (`com.oldgods.render.urp` and `com.oldgods.render.hdrp`):** Isolate URP/HDRP decals, custom passes, shaders, and lighting behind `IOldGodRenderAdapter`.
- **Modular Pantheon Packs (`com.oldgods.pack.<god_slug>`) and optional `com.oldgods.anthology`:** May depend on Core and never on each other.

## Asset Store and Brand Hygiene

- **Publisher Baseline:** Evermore Interactive is pending formal trademark clearance. Do not claim registered trademark status.
- **Naming and Domain Hygiene:** Never prefix product titles, publisher names, domains, or support emails with "Unity" or embed "unity" in domains or emails.
- **Editor Menu Hygiene:** Place custom Unity Editor menu items only under `Window/OldGods/...` or `Tools/OldGods/...`.
- **Audio and Packaging Hygiene:** Keep relative paths under 140 characters, UPM packages under 700 MB, and use lossless WAV/FLAC audio source assets.

## IP and Provenance Hygiene

- Treat `Docs/SourceExtracts/`, `Docs/SOURCE_MANIFEST.json`, and `Docs/TRACEABILITY_MATRIX.md` as immutable private provenance archives. Never modify or publish their contents, and exclude them from shipping packages and archives.
- Never introduce third-party franchise identifiers, including Nyalotha or variants, into shipping C# code, namespaces, asset filenames, ScriptableObjects, lore, metadata, or marketing copy.
- Never add credentials, API keys, tokens, personal data, or real-person profiling/coercion functionality.

## Validation and Truthfulness

- Add or update focused NUnit EditMode/PlayMode tests for behavior changes.
- Run `node Tools/validate-repository.mjs` after every structural or source change.
- Never claim live Unity 6.0/6.3 compilation, Test Runner execution, profiler budgets, or legal/trademark clearance unless they are actually executed and verified.
- Taylor James Frey retains final authority over licensing, intellectual property, trademark clearance, security settings, pricing, supported Unity versions, releases, and publication.
