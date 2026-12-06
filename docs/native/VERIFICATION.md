# Verification and current evidence

[Master index](../../PLAN.md) · [Discovery results](DISCOVERY.md) · [First delivery](FIRST_TOOL.md)

## Evidence policy

Prefer source inspection, isolated model tests, syntax/type checks, platform builds and independent review. Do not repeatedly launch the original MAE UI or run broad acceptance suites after each patch. Feature acceptance concerns the native implementation, not execution of the original extension.

Source-backed discovery is complete for the programming plan. No runtime conclusion follows from reading source. The small authored solver probe below establishes only that library/API feasibility; it is not an AM app build, native UI test or MAE trajectory comparison.

## P15 Completion checks

Run these checks as the implementation becomes available, not as another preliminary research gate:

1. **P10/P12 isolated core:** compile/test without Android/Skia. Verify finite poses, pair contacts, static obstacles/walls, angular response, reset/replay, material/weight changes, first-pose identity, frame/substep/time-scale rules, angle unwrapping, cancellation and resource limits.
2. **P11/P13 model/edit tests:** snapshot identity/unsupported inputs, pivot/sign conversion, native timestamp serialization/round-trip, existing-key protection, all-or-nothing multi-layer candidate, stale/locked/recording rejection, no-op/refusal reporting, synchronous publication failure and exact undo/redo. Run setup XML round-trip and save-queue failure/recovery checks.
3. **Platform compilation:** Android arm64 and Windows x64 shared/native compilation on adequately provisioned hosts using upstream's documented JDK 21/SDK/NDK. Preserve inherited targets and report untested platforms honestly. Inspect inherited workflow triggers before dispatch; no PR/issue coordination is required.
4. **One focused native milestone:** select at least two real layers plus a static obstacle, preview actual collision/rotation in the renderer, cancel without edits, bake editable keys, undo/redo and save/flush/reopen. Confirm baked/native-preview samples agree and unrelated content is unchanged. A synthetic canvas or solver-only demo does not pass.

Independent exact-commit review is required before integrating project-mutation/history/security-sensitive code. Correct code and a compiler pass still do not establish native UI or durable persistence behavior.

## Recorded discovery and feasibility

| Check | Observed result | Limits |
|---|---|---|
| Original input identity | Archive SHA-256 recorded; five inspected frontend/library files match their original members byte-for-byte | No decoder/source-fidelity or original runtime claim |
| Existing AM tool overlap | Pinned Community C/Rust/wrapper source inspected: independent fall/floor behavior, not general rigid-body collision | Shipped WASM binary was not executed or proven identical to either source build |
| Native integration | Selection, preview override, coordinate matrix, keys, history and save paths source-inspected | Not native runtime acceptance |
| Solver artifact | dyn4j 5.0.2, 486543 bytes, published checksum matched; now declared in the core and included by both app build definitions | Full app linkage/packaging not yet built |
| Solver API/behavior probe | Authored Java source compiled with `javac --release 8`; ran on OpenJDK 27; pair contacts, floor bounce, contact-induced angular motion, finite poses and repeat replay passed | Not JDK 21 app compilation, Android/Windows proof or comparison with original MAE |
| Portability inspection | Ordinary core class version 50; 295 classes scanned, no AWT/Swing references or bundled native libraries found | `jdeps` absent; bounded reference scan is not full Android API verification |
| Planning checks | P10 index/specification links and work-row checks passed; `git diff --check`, generated-notice freshness and comment-free source checks passed | No feature completion follows from Markdown checks |
| AM Android/Windows builds | Not run | Space-constrained host lacks full documented setup; use suitable build host for P15 |
| P10 core implementation | JDK 21 / Gradle 9.8.2 clean build: 22 local tests pass; JVM 17 JAR and full dependency notice verified; both parent-plugin layouts/consumer pass; Linux and Windows core CI successful at a827fbc57 | [Detailed record](CORE.md); source review found no blocking defects; no app/renderer acceptance |
| P12 production simulation | 54 local core tests pass; Linux/Windows core CI successful at 99eea7756; independent source review found no blocking defects | [Behavioral and numerical record](SIMULATION.md): real contacts/rotation/materials/walls, deterministic sampling, cancellation and budget guards; no native editor acceptance |
| Native UI/undo/persistence | Editor integration not implemented / not run | P11/P13/P14/P15 remain to execute |

The probe source SHA-256 is `171b9c1b7cc84091945a626036dec810aad1c1cbd6a298271cdceb4a6addaf57`. It runs authored numeric scenes against the chosen public library only; no original host/frontend code is evaluated. Probe and JAR stay in local research, not this public repository.

The optional REA static graph request timed out without a typed analysis result and was not retried. It supplies no coverage/acceptance evidence; direct source inspection and archive hashes were used instead. There is no dependency on repairing that optional graph before coding the core.

## Planning check

Run `python3 -B tools/check_native_plan.py` and `git diff --check` for the updated index/specifications. The checker validates local links/anchors and work-row statuses and rejects coordination/private-host-path links; it does not fetch URLs or test application behavior. Six negative checker cases were checked during foundation setup.

Record exact implementation commits, commands, environment, results and limitations as coding proceeds. Do not transplant passing Maria probes as this fork's evidence or describe unavailable checks as passed. Full builds need the disk/toolchains in [upstream build instructions](../BUILD.md), not an opportunistic multi-GB installation on the setup host.
