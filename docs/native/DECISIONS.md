# Native fork decisions

[Master index](../../PLAN.md) · [Baseline](BASELINE.md)

## D001 Native features instead of AE compatibility

Status: approved direction by the human on 2026-12-05.

Deliver the useful MAE-style functionality in AbsentMotion rather than make the original Adobe extension execute. The human explicitly approved pausing the compatibility layer and starting a fresh AM fork. Preserve Maria/research, do not delete or mark its unfinished objective complete.

Consequences:

- No new AE API emulation, CEP renderer, JSXBIN execution pipeline or QuickJS worker under this plan.
- Native calculations and real editor/keyframe operations replace compatibility infrastructure. A port must actually calculate/apply its result, not return mocked success to original function names.
- Feature parity is checked from behavior and real native project outcomes. Original-package execution is not an acceptance criterion for this fork.
- Original packages, decoded source and private captures remain outside Git. Do not transplant private source/assets into this public fork.

## D002 Markdown is the work tracker

Status: approved by the human on 2026-12-05.

[PLAN.md](../../PLAN.md) is the master list, linking focused specifications, decisions and verification evidence. Stop GitHub issue/PR coordination. Leave old issue history unchanged; do not close it as successful or migrate its claims/leases into the new plan. Do not introduce a parallel task-board source of truth.

Keep work small and outcome-based. Record only actual completion evidence. New subdocuments should describe concrete work, not recreate dozens of speculative tickets.

## D003 Release pin and platform focus

Status: selected setup baseline; fork platform build proof is required by P15.

Start from upstream 5.5.0 at `0ce2335980d0018c0334016172515dfcc1a23d70`, not the older Maria baseline. Android arm64 and Windows x64 are the first delivery targets. Preserve shared code portability and inherited other platforms; do not claim their verification from these two targets.

Newer upstream versions require a deliberate rebase/merge with recorded source/build impact, not an automatic moving dependency. Fork release/installers/signing/branding are not established by the upstream release badge.

## D004 Native integration and reuse policy

Status: technical implementation selection after completed source discovery and an authored solver probe.

Use a first-party Kotlin/JVM core with pinned `org.dyn4j:dyn4j:5.0.2`. It provides genuine rigid contacts/angular response/joints without a new JS runtime or native ABI dependency. Reuse AM's selected layers, bounds/outlines, `previewChange`, scene model, history and save queue. The inspected Community Text Physics sources simulate independent fallers; do not expand that approximation and label it a complete collision engine. Preserve it and its trust checks unchanged.

The reference frontend uses Matter.js 0.20.0. Native feature/workflow parity does not imply bit-identical contacts, sleeping or trajectories across different solvers. Implement explicit unit/material mappings and native acceptance tests; do not claim a literal engine port. The initial deliverable includes interacting layers, static obstacles, rotation, real preview and editable position/rotation bake, not just analytic free fall.

Reuse Maria work only when an independently useful native/editor change is identified and verified against this baseline. No compatibility package/bridge/runtime stack is needed. Keep original source/assets private and add the selected public dependency's notices through the existing mechanism.

Independent source review remains required for security or project-corruption risks; it is not a requirement to ask the human to approve every ordinary coding step. Ask for genuinely consequential product/behavior changes, not routine implementation details. See [discovery](DISCOVERY.md) and [first-delivery programming steps](FIRST_TOOL.md).

## D005 Discover first and plan programming

Status: explicit human instruction on 2026-12-05.

The previous index deferred discovery and over-narrowed the first feature before reading the frontend. That was corrected by inspecting archive-matched original source, both public Text Physics backends, AM integration and a concrete solver probe. The master index now contains programming batches with files, mappings, dependencies and tests. No further generic discovery/scope phase is a prerequisite for P10. Unexecuted platform/UI verification remains honest acceptance work, not a reason to postpone the isolated core.
