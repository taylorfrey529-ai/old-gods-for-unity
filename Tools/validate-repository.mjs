#!/usr/bin/env node

import fs from "node:fs";
import path from "node:path";
import process from "node:process";

const root = path.resolve(path.dirname(new URL(import.meta.url).pathname), "..");
const failures = [];
const passes = [];

function pass(message) {
  passes.push(message);
}

function fail(message) {
  failures.push(message);
}

function requireFile(relativePath) {
  const absolute = path.join(root, relativePath);
  if (!fs.existsSync(absolute) || !fs.statSync(absolute).isFile()) {
    fail(`Missing required file: ${relativePath}`);
    return null;
  }
  pass(`required file ${relativePath}`);
  return absolute;
}

function walk(directory) {
  if (!fs.existsSync(directory)) return [];
  const results = [];
  for (const entry of fs.readdirSync(directory, { withFileTypes: true })) {
    const absolute = path.join(directory, entry.name);
    if (entry.isDirectory()) results.push(...walk(absolute));
    else results.push(absolute);
  }
  return results;
}

function parseJson(relativePath) {
  const absolute = requireFile(relativePath);
  if (!absolute) return null;
  try {
    const value = JSON.parse(fs.readFileSync(absolute, "utf8"));
    pass(`valid JSON ${relativePath}`);
    return value;
  } catch (error) {
    fail(`Invalid JSON ${relativePath}: ${error.message}`);
    return null;
  }
}

function stripCSharpTrivia(source) {
  let output = "";
  let state = "code";
  for (let i = 0; i < source.length; i += 1) {
    const c = source[i];
    const n = source[i + 1];

    if (state === "code") {
      if (c === "/" && n === "/") { state = "line"; output += "  "; i += 1; }
      else if (c === "/" && n === "*") { state = "block"; output += "  "; i += 1; }
      else if (c === '"') { state = "string"; output += " "; }
      else if (c === "'") { state = "char"; output += " "; }
      else output += c;
    } else if (state === "line") {
      if (c === "\n") { state = "code"; output += "\n"; } else output += " ";
    } else if (state === "block") {
      if (c === "*" && n === "/") { state = "code"; output += "  "; i += 1; }
      else output += c === "\n" ? "\n" : " ";
    } else if (state === "string") {
      if (c === "\\") { output += "  "; i += 1; }
      else if (c === '"') { state = "code"; output += " "; }
      else output += c === "\n" ? "\n" : " ";
    } else if (state === "char") {
      if (c === "\\") { output += "  "; i += 1; }
      else if (c === "'") { state = "code"; output += " "; }
      else output += c === "\n" ? "\n" : " ";
    }
  }
  return output;
}

function validateBalancedCSharp(file) {
  const source = stripCSharpTrivia(fs.readFileSync(file, "utf8"));
  const stack = [];
  const pairs = new Map([["}", "{"], [")", "("], ["]", "["]]);
  for (const c of source) {
    if (c === "{" || c === "(" || c === "[") stack.push(c);
    else if (pairs.has(c) && stack.pop() !== pairs.get(c)) return false;
  }
  return stack.length === 0;
}

const required = [
  "README.md",
  "AGENTS.md",
  "GEMINI.md",
  ".geminiignore",
  ".github/copilot-instructions.md",
  ".github/CODEOWNERS",
  "SECURITY.md",
  "CONTRIBUTING.md",
  "LICENSE.md",
  "Packages/manifest.json",
  "Packages/com.oldgods.core/package.json",
  "Packages/com.oldgods.anthology/package.json",
  "Docs/SOURCE_MANIFEST.json",
  "Docs/EXTRACTION_REPORT.md",
  "Docs/TRACEABILITY_MATRIX.md",
  "Docs/OWNERSHIP_AND_PRIVACY.md",
  "Docs/VALIDATION_REPORT.txt",
  "Docs/GITHUB_COPILOT_INTRODUCTION.md",
  "Dist/com.oldgods.core-1.0.0.tgz",
  "Dist/com.oldgods.anthology-1.0.0.tgz",
  "Dist/SHA256SUMS.txt"
];
required.forEach(requireFile);

const projectManifest = parseJson("Packages/manifest.json");
const corePackage = parseJson("Packages/com.oldgods.core/package.json");
const anthologyPackage = parseJson("Packages/com.oldgods.anthology/package.json");

if (projectManifest?.dependencies?.["com.oldgods.core"] === "file:com.oldgods.core") pass("core embedded package reference");
else fail("Project manifest does not reference the embedded core package.");
if (projectManifest?.dependencies?.["com.oldgods.anthology"] === "file:com.oldgods.anthology") pass("anthology embedded package reference");
else fail("Project manifest does not reference the embedded anthology package.");
if (corePackage?.name === "com.oldgods.core" && corePackage?.version === "1.0.0") pass("core package identity");
else fail("Core package identity/version is invalid.");
if (anthologyPackage?.dependencies?.["com.oldgods.core"] === "1.0.0") pass("anthology dependency on core");
else fail("Anthology package must depend on core 1.0.0.");

const asmdefs = walk(path.join(root, "Packages")).filter(file => file.endsWith(".asmdef"));
for (const file of asmdefs) {
  try { JSON.parse(fs.readFileSync(file, "utf8")); }
  catch (error) { fail(`Invalid asmdef ${path.relative(root, file)}: ${error.message}`); }
}
if (asmdefs.length >= 3) pass(`${asmdefs.length} assembly definitions parsed`);
else fail(`Expected at least 3 assembly definitions; found ${asmdefs.length}.`);

const csharp = walk(path.join(root, "Packages")).filter(file => file.endsWith(".cs"));
if (csharp.length >= 20) pass(`${csharp.length} C# source files present`);
else fail(`Expected at least 20 C# files; found ${csharp.length}.`);

const legacyShippingTerms = /N['’]?zoth|Y['’]?shaarj|Yogg[-']?Saron|Il['’]?gynoth|Hermaeus\s+Mora/i;
for (const file of csharp) {
  const relative = path.relative(root, file);
  const source = fs.readFileSync(file, "utf8");
  if (!validateBalancedCSharp(file)) fail(`Unbalanced C# delimiters: ${relative}`);
  if (relative.includes(`${path.sep}Runtime${path.sep}`) && /\bUnityEditor\b/.test(source)) fail(`Runtime source references UnityEditor: ${relative}`);
  if (!/namespace\s+OldGods\.(Core|Anthology)(\.|\s|\{)/.test(source)) fail(`Unexpected namespace root: ${relative}`);
  if (legacyShippingTerms.test(source)) fail(`Legacy third-party identifier in shipping C#: ${relative}`);
}
if (!failures.some(item => item.includes("C#") || item.includes("namespace") || item.includes("UnityEditor") || item.includes("Legacy"))) {
  pass("C# balance and namespace boundary checks");
}

const sourceManifest = parseJson("Docs/SOURCE_MANIFEST.json");
if (sourceManifest?.documentCount === 58 && sourceManifest?.entries?.length === 58) pass("58-document source manifest");
else fail("Source manifest must contain exactly 58 extracted PDFs.");

if (sourceManifest?.entries) {
  const ids = new Set();
  for (const entry of sourceManifest.entries) {
    if (!entry.driveFileId || ids.has(entry.driveFileId)) fail(`Empty or duplicate Drive file ID at manifest index ${entry.index}.`);
    ids.add(entry.driveFileId);
    if (!entry.localExtractPath || !fs.existsSync(path.join(root, entry.localExtractPath))) fail(`Missing local extract for manifest index ${entry.index}.`);
  }
  if (ids.size === 58) pass("unique Drive provenance IDs and local extracts");
}

console.log(`Old Gods repository validation: ${failures.length === 0 ? "PASS" : "FAIL"}`);
for (const item of passes) console.log(`[PASS] ${item}`);
for (const item of failures) console.error(`[FAIL] ${item}`);
console.log(`Summary: ${passes.length} passed, ${failures.length} failed, ${csharp.length} C# files, ${asmdefs.length} asmdefs.`);
process.exitCode = failures.length === 0 ? 0 : 1;
