# Gemini CLI instructions

Before proposing or making changes, read `AGENTS.md`, `README.md`, `.github/copilot-instructions.md`, and `Docs/IMPLEMENTATION_STATUS.md`. Follow those documents as the repository's source of truth.

- Keep `com.oldgods.core` generic and `com.oldgods.anthology` optional; Core must not depend on Anthology.
- Target Unity 2022.3 LTS and preserve deterministic, data-driven runtime behavior.
- Do not modify `Docs/SourceExtracts/`, `Docs/SOURCE_MANIFEST.json`, or other provenance records. Do not quote, summarize, or publish source-archive contents.
- Do not add credentials, private data, third-party franchise identifiers to shipping code, or real-person profiling/coercion functionality.
- Add or update focused NUnit tests for behavior changes. Run `node Tools/validate-repository.mjs` after structural or source changes. Do not claim Unity compilation or Test Runner validation unless Unity actually ran.
- Taylor James Frey retains final authority over licensing, intellectual property, security settings, supported Unity versions, releases, and publication.
