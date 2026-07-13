# Extraction and Reconstruction Report

Date: 2026-07-13  
Source folder: `👁️‍🗨️Old Gods for Unity💲`  
Drive folder ID: `1FJLcV3chiiEW1kthzLjkBrOUE5j4XdbI`

## Results

- 58 of 58 direct-child PDFs inventoried.
- 58 of 58 text layers extracted without connector failure.
- 20 PDFs classified with a high C#/Unity signal.
- 18 PDFs classified with a medium code or system-design signal.
- 20 PDFs classified primarily as design, visual, narrative, or reference material.
- Every extracted source is preserved under `SourceExtracts/` and indexed in `SOURCE_MANIFEST.json`.

## Reconstruction policy

Raw text from chat-export PDFs was not copied directly into shipping assemblies. The exports contain page headers, labels such as `C#`, line interleaving, duplicated namespaces, prose inserted inside declarations, partial methods, and incompatible proof-of-concept namespaces. Treating this OCR/text-layer output as compilable code would create a broken package.

Instead, the repository reconstructs the recurring systems as coherent production-oriented modules:

- runtime bootstrap and ordered services;
- deterministic scheduling and typed events;
- ten-channel resonance model;
- graph asset, validation, and deterministic propagation;
- data-driven entity, ritual, cult, event, manifestation, relic, and pack contracts;
- ritual execution, threat tiers, world state, JSON snapshots, and journal;
- editor validation and graph inspection;
- five original archetype controllers;
- one shared ability framework replacing duplicated spellbook implementations;
- automated static validation and Unity Test Runner tests.

## Validation boundary

Repository structure and source hygiene are validated by `Tools/validate-repository.mjs`. The package still requires compilation and Test Runner execution inside an owner-approved Unity editor before a release tag.

## Excluded from shipping runtime

- chat UI labels and OCR contamination;
- duplicated or incomplete proof-of-concept blocks;
- real-person cognitive modeling and real-world persuasion concepts;
- third-party franchise names as package, namespace, type, or commercial content identifiers;
- image-generation prompts and large visual references;
- claims of consciousness, immortality, or external system control.

These remain available only in the private source archive for provenance and owner review.

