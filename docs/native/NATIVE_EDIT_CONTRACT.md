# N00 Native timing, coordinates and edit contract

[Master index](../../PLAN.md) · [First tool](FIRST_TOOL.md) · [Verification](VERIFICATION.md)

This is the next focused engineering prerequisite, not an implemented transaction layer. Establish these rules from the pinned native model before selecting a physics solver or writing keyframes.

## Source findings at the pinned baseline

- [MediaTab project adapter](../../shared/kotlin/app/absentmotion/ui/editor/MediaTab.kt#L110-L168) is the actual custom-tool commit adapter. It replaces a property's entire key list, clamps times to the clip span, normalizes to layer-relative `Float` time, deduplicates equal times, negates rotation and skips missing/locked layers. It is a reference, not a safe bounded-range bake contract.
- [Keyframe serialization](../../shared/kotlin/app/absentmotion/model/Keyframes.kt#L75-L83) rounds normalized key times to six decimal places. Samples can collide after serialization even if their original project times differ.
- [Scene timing](../../shared/kotlin/app/absentmotion/model/Scene.kt#L68-L74) distinguishes frame starts and frame centers. Do not accidentally mix the playhead sample, simulation origin and baked key grid.
- [Editor edit and grouping](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L411-L449) includes recording, lock refusal and grouped undo behavior. `oneStep` is not automatic rollback. [History editing](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L642-L665) needs an explicit success/failure audit before it can establish all-or-nothing application.

These are static source observations, not runtime or persistence acceptance.

## Required rules and tests

### Time

Define the initial snapshot time, frame-start/center convention, project versus focused-group time, layer clip start/end, endpoint inclusion and before/after-range hold. Use the native project frame grid rather than an assumed reference frame rate. Reject out-of-span requests rather than silently clamp them.

Validate monotonic, unique key times both before and after the exact native serialization/round-trip. Reject collisions or excessive sample counts before editing; never discard samples silently.

### Coordinates and supported inputs

Specify native project origin/axis direction, location versus body center/pivot, size/scale units and stored/public rotation sign. Verify the renderer/model mapping rather than copy an AE transform approximation.

The first slice is intentionally narrow: one unlocked, unparented flat rectangle with supported identity/static transforms. Specify exactly what identity means in this model. Reject tilt/skew, parenting/group focus, effects/value links or other time-varying transforms unless separately covered. Absence of ordinary keys alone does not prove a static world transform.

### Existing animation

Initially reject all existing position animation, including keys outside the requested range, plus unsupported linked/effect-driven position. The upstream whole-list replacement would otherwise destroy outside-range data. A future range-preserving merge needs its own explicit rules and regression checks. Do not clear rotation, expressions or unrelated properties as a side effect of a position-only tool.

### Apply and history

1. Capture the root project, focus/group path, layer identity, clip span and relevant content on the editor owner context.
2. Calculate and validate a complete immutable candidate scene without incremental edits or history changes.
3. Revalidate the same project/focus/layer/content, lock state and cancellation immediately before applying. Stop or explicitly refuse playback/recording to avoid recording-mode edits.
4. Perform one guarded native edit. Establish how lock refusal, no-op and failure are reported; do not display success merely because a void method returned.
5. Verify exact undo/redo, failure/no-op behavior and save/reopen. If publication/history can fail midway, strengthen that boundary instead of assuming grouping rolls it back.

N00 is complete when source-backed rules and focused regression tests cover these mappings, quantization and guarded single-edit behavior. Native UI/persistence proof remains part of N01; this contract does not certify a feature by itself.
