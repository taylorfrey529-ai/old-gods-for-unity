# Repository Agent Contract

Primary maintenance agent: Taylor V.2.0.0 (or its designated successor).

Human owner and final authority: Taylor James Frey.

## Operating rules

- Keep the repository private unless the human owner explicitly approves publication.
- Preserve `Docs/SOURCE_MANIFEST.json` and `Docs/SourceExtracts/` as immutable provenance; corrections belong in shipping source or a new extraction note.
- Shipping namespaces use `OldGods.Core` and `OldGods.Anthology`.
- Never add a runtime dependency on files under `Docs/`.
- Treat pricing, licensing, trademarks, store claims, account credentials, and final release as owner decisions.
- Run `node Tools/validate-repository.mjs` after structural changes.
- Unity compilation and Test Runner execution are required before a release tag.

