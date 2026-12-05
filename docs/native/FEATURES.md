# Native feature inventory

[Master index](../../PLAN.md) · [First tool proposal](FIRST_TOOL.md)

## P01 Inventory before implementation

The target is MAE-style motion/physics behavior, not arbitrary AE plugin support. The table below is an initial investigation map, not a completed MAE catalog or a list of implemented features.

Inspect the existing private behavioral reference locally, without copying its code/assets into this repository. Compare each relevant control/workflow with upstream AM before selecting a solver or duplicating a feature. Record enough input/output behavior to write native tests. Ordinary source inspection does not require repeatedly launching the original MAE UI.

## Private host-reference assessment

The human supplied a readable decompiled host reference on 2026-12-05. Focused static assessment found selection/composition snapshots, approximated geometry, per-frame transform sampling and import of externally prepared motion tracks into new/duplicated compositions. The bake path can remove existing animation; that is not an instruction to copy destructive behavior into this native tool.

This file is host-side geometry/bake plumbing. It does not establish the frontend's solver, gravity defaults, collision/material rules, preview determinism or full control coverage. Approximate geometry, duplicate declarations and swallowed exceptions prevent a fidelity claim. No original code was executed. The private source is not included here.

## Initial capability map

| Capability to investigate | Upstream evidence / starting point | Native work to establish |
|---|---|---|
| Select layers and obtain shape/world transforms | Existing native editor and keyframes; current coordinate behavior not yet audited here | Supported kinds, bounds, pivot/anchor, scale/rotation, grouping, locked layers and animated inputs |
| Gravity and rigid-body motion | Upstream advertises Text Physics; its implementation is not in the inspected common Kotlin sources | Whether existing code covers reusable simulation or only a limited text workflow; confirm a general shape gap |
| Body/material controls | No parity claim yet | Reference-supported static/dynamic behavior, mass/density, friction, restitution and initial velocity; document ranges/units |
| World controls and contacts | No parity claim yet | Gravity, boundaries, floor/collision behavior and time stepping actually needed by the reference |
| Preview/scrub and repeatable simulation | Native editor playback exists; no physics-preview parity established | Deterministic inputs, reset/cancel, frame sampling and correspondence between preview and baked result |
| Bake to editable keyframes | Existing project keyframe interface in AM tools; native commit semantics need audit | Correct time/property mapping, atomic application, undo/redo, range handling and save/reopen |
| Complex geometry and relationships | Native paths/groups exist; no reference coverage verified | Needed polygons/concavity, parenting, compound bodies and constraints; do not promise unsupported cases |

## P01 acceptance

- First bound the relevant N01 workflow and minimum controls, separating confirmed behavior from guesses. Do not wait for the entire future feature catalog before coding the selected slice.
- Map existing upstream implementation to each confirmed requirement; link concrete source locations and note untested behavior.
- Confirm or revise N01 before adding a dependency or user-facing control. If upstream already covers it, improve/reuse that path rather than build a parallel copy.
- Specify native behavior, tolerances and cases needing a native end-to-end check. The host reference alone cannot establish simulation parity; obtain frontend/reference evidence before promising comparable trajectories. Do not silently replace exact requirements with visually plausible approximations.
- Keep private references local. Public specs contain behavior, not private source, assets, paths or raw captures.

## Later capabilities

N02 expands only after the first complete tool is accepted. Candidate areas are multi-body interactions, richer geometry/materials, contacts, constraints, preview quality and broader bake workflows. Their exact order depends on the completed inventory, not an assumed feature list.

Each selected expansion gets a focused specification linked from the master index, with supported inputs, unsupported-input behavior, model/edit boundaries, acceptance and verification. No blanket claim of full MAE parity until all confirmed requirements have evidence.
