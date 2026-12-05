# N01 First complete native tool: gravity bake

[Master index](../../PLAN.md) · [Feature inventory](FEATURES.md) · [Native edit contract](NATIVE_EDIT_CONTRACT.md) · [Verification](VERIFICATION.md)

## Status and purpose

Proposed vertical slice, blocked on the relevant P01 gap/behavior findings, N00's native time/edit contract and a usable B01 build baseline. This is ballistic position animation, not a completed rigid-body solver or MAE parity claim. A rectangle is an intentional integration boundary, not a mathematical requirement for free fall. Revise the slice if existing Text Physics code already supplies a better starting point.

Deliver one useful native editor operation from controls through calculation to persistent, undoable keyframes. A standalone solver, synthetic rectangle display or form that cannot change a real project does not complete N01.

## Initial supported workflow

1. Open a native project and select one unlocked, unparented flat rectangle. N00 must define identity pivot/scale/rotation and prove static input; reject unsupported links/effects and all existing position keys.
2. Open a native gravity-bake control surface from the existing layer-tool UI.
3. Choose a bounded time range and gravity. Proposed first behavior is zero initial velocity and analytic constant acceleration in native pixel/second units after the N00 audit. These are new tool choices, not recovered MAE defaults.
4. Calculate deterministic position samples using the agreed project frame grid/endpoints. No floor, bounce, contacts or rotation simulation in N01; those require a later selected specification, not an undefined optional branch.
5. Validate times after native serialization, then apply editable position keyframes as one guarded native edit. Preserve unrelated properties/content and the specified before/after-range behavior.
6. Undo/redo, save/reopen and scrub/play the project to check the actual native result.

Rotating/scaled/parented/animated inputs, multiple bodies, complex paths and any existing position keys, including outside the requested range, are not implicitly supported. Either P01 expands the specification with evidence, or the UI rejects them before mutation with a clear explanation. Do not flatten unknown transforms or overwrite animation silently.

## Calculation and editor boundary

Use existing native project/layer identifiers and the authoritative transform/time conventions, not a second AE-shaped document model. Snapshot inputs on the editor owner context; calculate from immutable values away from UI-sensitive state. Bound duration, sample count and numerical ranges. Reject non-finite inputs/results and duplicate/non-monotonic sample times.

Before applying results, revalidate current project/layer identity and relevant revision/content. Switching projects, deleting/locking/modifying the layer, cancellation or failure must not produce stale or partial edits. Use the existing native edit/undo mechanism where it actually supports atomic multi-keyframe application; source-inspect it first and strengthen it if necessary. Do not claim atomicity from a method name.

Keep simulation output separate from persistence. Precompute a complete immutable candidate and apply it once; undo grouping is not rollback. Failed validation must leave keys, history and the saved project unchanged. Initially reject all existing position animation, not merely overlapping keys: the inherited adapter replaces whole lists. Range-preserving merge is future work. See N00 for playback/recording, focus/lock checks, serialized-time collisions and explicit success reporting.

## Acceptance

- Native controls operate on a real supported layer; calculations are not named-command stubs or canned success.
- Finite, deterministic samples obey the approved time/coordinate contract and selected settings, including no-motion and boundary cases.
- Native keyframes match expected sampled values and timing; unrelated content/properties remain unchanged.
- One undo restores the exact pre-bake state; redo restores the baked state. Save/reopen retains the result.
- Stale selection/project, unsupported geometry/animation, bad numeric input, cancellation and calculation/apply failure cause no partial mutation.
- Android arm64 and Windows x64 type/build evidence is recorded. A focused native editor check verifies application/undo/persistence before calling the slice complete.

## Implementation checklist

- [ ] Audit existing editor/tool/keyframe/undo integration and upstream Text Physics overlap.
- [ ] Specify units, timing, supported transforms, limits and existing-key policy from P01 findings.
- [ ] Implement a pure calculation model with focused deterministic/negative tests.
- [ ] Implement native controls and guarded atomic keyframe application.
- [ ] Obtain independent exact-commit review of mutation/undo and stale-state handling.
- [ ] Record type/build checks and the minimal meaningful native UI/persistence evidence.

Source-only checks can advance implementation but do not satisfy the final native-edit acceptance by themselves.
