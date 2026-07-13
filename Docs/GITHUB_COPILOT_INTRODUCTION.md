# Introduction to GitHub Copilot

GitHub Copilot is an AI coding assistant that can help explore this repository, explain unfamiliar systems, draft focused implementations, suggest tests, and improve documentation. It accelerates development; it does not replace code review, Unity compilation, security review, or owner approval.

## How Copilot should work here

Copilot receives repository-specific guidance from `.github/copilot-instructions.md`. Those instructions establish the package boundary, Unity compatibility target, deterministic-simulation rules, validation command, private-source restrictions, and owner-only decisions.

Good uses include:

- explaining the Core service lifecycle or resonance graph;
- drafting an NUnit regression test before changing runtime behavior;
- adding a new neutral anthology archetype without coupling Core to Anthology;
- identifying duplicated code and proposing a narrow refactor;
- improving XML documentation and package authoring instructions;
- reviewing a diff for nondeterminism, missing null handling, or `UnityEditor` leakage.

Copilot should not:

- modify the 58 source extracts;
- expose private Drive-derived material in public output;
- generate or store credentials and tokens;
- approve legal, IP, security, pricing, or release decisions;
- claim a Unity test passed unless Unity actually ran it;
- convert real-person influence or profiling concepts into software.

## Suggested first prompts

1. `Explain the OldGods.Core service initialization and shutdown order. Do not change files.`
2. `Review RuntimeGraph.Step for determinism and propose tests before editing.`
3. `Create an Edit Mode test for the reported ritual behavior, keeping the public API stable.`
4. `Draft a new original anthology archetype that depends only on OldGods.Core abstractions.`
5. `Review this pull request against AGENTS.md and .github/copilot-instructions.md.`

## Secure working habit

Keep the repository private, inspect every generated diff, use small branches and pull requests, run the static validator, run Unity tests when available, and require owner review for release-sensitive changes.

