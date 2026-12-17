# Old Gods for Unity

Private, agent-maintained Unity repository reconstructed from the 58 PDFs in the Google Drive folder `👁️‍🗨️Old Gods for Unity💲`.

The repository contains two embedded Unity Package Manager packages:

- `com.oldgods.core` — deterministic graph-driven simulation, resonance, rituals, events, cults, manifestations, persistence, validation, and editor tooling.
- `com.oldgods.anthology` — five original cosmic archetype controllers and a reusable ability framework derived from the strongest engine and spellbook concepts in the source archive.

The shipping packages deliberately use neutral original names. Exact source text, Drive identifiers, extraction notes, and legacy terminology are retained privately under `Docs/SourceExtracts/` for traceability.

## Open in Unity

1. Clone or extract this repository.
2. Open the repository root as a Unity project using Unity 2022.3 LTS or a later owner-approved editor version.
3. Let Package Manager resolve `Packages/manifest.json`.
4. Open **Window → General → Test Runner** and run Edit Mode tests.
5. Open **Old Gods → Validation** and validate installed pack assets.

## Package-only installation

In another Unity project, use **Package Manager → Add package from disk** and select:

- `Packages/com.oldgods.core/package.json`, then
- `Packages/com.oldgods.anthology/package.json`.

## Repository validation

```bash
node Tools/validate-repository.mjs
```

This static validator checks package metadata, assembly-definition JSON, namespace boundaries, source balance, source provenance, and required files. It does not replace compilation with Unity assemblies.

## GitHub Copilot

GitHub Copilot is configured through `.github/copilot-instructions.md` to respect the Core/Anthology boundary, Unity 2022.3 compatibility, deterministic simulation rules, private provenance archive, and owner approval gates. Start with [Docs/GITHUB_COPILOT_INTRODUCTION.md](Docs/GITHUB_COPILOT_INTRODUCTION.md).

## Gemini CLI

The repository includes [`GEMINI.md`](GEMINI.md) for Gemini CLI project guidance. To use the CLI from your own machine:

```bash
npm install -g @google/gemini-cli
cd old-gods-for-unity
gemini
```

Sign in when prompted. Gemini CLI runs against the local checkout; it is not installed into the GitHub repository. Gemini CLI account and plan availability can change, so check the [official installation](https://geminicli.com/docs/get-started/installation) and [authentication](https://geminicli.com/docs/get-started/authentication) docs first. The upstream project currently positions Gemini CLI primarily for Gemini Code Assist Enterprise/Standard users; free and Google AI plan users may be directed to [Antigravity CLI](https://antigravity.google/product/antigravity-cli).

## Release boundary

The repository is implementation-complete as a developer preview, not commercially cleared. Unity editor compilation, Test Runner results, production assets, final licensing, trademark review, pricing, store claims, and release approval remain owner-gated.
