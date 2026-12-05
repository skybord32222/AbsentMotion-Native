# Programming cohorts after the first rigid-body delivery

[Master index](../../PLAN.md) · [Confirmed feature map](FEATURES.md) · [First delivery](FIRST_TOOL.md)

These are implementations of features found in the reference source, not tickets to discover whether they exist. Keep the same immutable input/result pipeline, native scene writer and preview source of truth. Do not expose unfinished controls as successful no-ops.

## P20 Geometry and transform support

Add core `ColliderGeometry.kt` and shared `PhysicsOutlineAdapter.kt`. Extend the existing renderer outline query into bounded contour samples for shape/text/drawing layers. Apply the native layer/world matrix, flatten curves to a documented pixel tolerance, validate winding/degeneracy, decompose simple concave contours with dyn4j decomposition and create multiple fixtures per native layer. Implement box/circle/hull/outline modes, padding, chamfer and sliver filtering as explicit geometry operations. Keep hole handling documented: an outer-hull collider must not be called an exact hole-preserving collider.

Add image-alpha contour extraction through native media access, not a hidden browser canvas. Reuse original native media decoding and preserve the distinction between alpha outline, shape outline and bounding proxy. Bound contour/vertex counts and fail visibly on invalid geometry; never silently replace a requested exact collider with a box.

Use native parent-chain/world-placement helpers to transform geometry into the flat solver world and convert resulting world poses back to native parent-local keys. Group focus gets explicit time/transform conversion. Tests: rotated/scaled/noncenter-pivot layers, concavity, text counters, stroke padding, alpha shapes, invalid outlines, parent scale/rotation, nested timing and round-trip pose preservation. No 3D/camera physics is implied.

## P21 Constraints and ropes

Add core `PhysicsJoints.kt`, native `PhysicsJointEditor.kt` and `PhysicsConstraintVisuals.kt`. Map body/world pinning and object hinges to revolute/pin joints; rigid distance and springs to distance-joint settings; chains to ordered links. Store anchors in body-local coordinates, with explicit world anchors for single-ended joints. Implement limits, damping, rest length, detach/delete and anchor reset.

Implement physical ropes as bounded hidden segment bodies/joints with stable ordering and sampled node tracks. Produce ordinary native animated path geometry for visible ropes/springs/bars rather than Adobe expressions. Preview and bake use the same node tracks. Deleting a referenced layer removes/refuses dangling constraints in one edit.

Tests: pinned pendulum, two-body hinge, rigid-length tolerance, damped spring, single-ended world anchor, chain endpoint stability, rope settling/reset, node-budget rejection, delete/undo and visible baked path persistence.

## P22 Kinematics and lifecycle gates

Add core `PhysicsBodyState.kt`, `KinematicTrack.kt`, `PhysicsTriggers.kt` and shared `NativeAnimationSampler.kt`. Implement dynamic/static/sleeping/kinematic/inactive roles, collision-group filtering, sensor fixtures/zones, scheduled/collision/sensor wake, layer in/out gates and release-to-dynamic behavior. Sample existing native transform keys, not an AE animation export adapter.

Drive kinematic pose/scale before solving the corresponding frame/substeps. Preserve velocity on release and explicitly wake contacted sleepers. For animated contours, update bounded fixtures from native outline samples and transfer moving-surface velocity so changing geometry can push other bodies. Preserve the source contour animation; do not bake its centroid as an extra drifting layer transform.

Add a non-destructive Bake to New Group path for animated sources: clone native layer data/IDs into a new embedded scene and bake there, leaving originals intact. Tests: delayed birth, inactive exclusion, hold/release, moving platform, scaling collider push, sleep/wake, collision masks, sensor trigger, animated-contour preservation, source-animation survival and grouped output undo.

## P23 World timeline and force behaviors

Add `PhysicsTracks.kt`, `PhysicsForces.kt` and `PhysicsMotionBehaviors.kt` in the core, plus native track/parameter controls. Implement gravity/wind direction/strength/time-scale tracks with linear/hold sampling, seeded turbulence, attract/repel fields with range/group/shape selection, facing/orientation and stable per-layer seeds. Sample parameters at explicit simulation time before each substep, never from clocks/random globals.

Implement the force/torque behavior family: Wiggle, Float, Pulse, Orbit, Swarm, Return Home, Face Motion and Look At. Keep force fields in the same typed stack model. Each behavior gets its own parameter schema, seed, evaluator and bounded acceleration/torque, not a generic string-dispatched original function bridge.

Use deterministic replay from the initial state for backward scrubbing; cache only results tied to the exact configuration/input identity. Tests: same-seed replay, different seeds, force-off identity, field group/range rules, force/torque bounds, track endpoints, simultaneous stacks, scrub versus preview/bake equality and reset of all per-run state.

## P24 Scale, spawning and clumps

Add `PhysicsScaleBehaviors.kt`, `PhysicsSpawns.kt`, `PhysicsClumps.kt` and native `PhysicsLayerFactory.kt`. Heartbeat/Inflate produce physical collider scaling plus explicit native scale tracks. Duplicator/emitter and Cell Split produce stable child IDs, template geometry/material, birth times and sampled tracks. Pop/Crumble produce death times and bounded fragments. Glue forms contact-driven compound/clump membership with derived member poses, rather than pretending that a sticky effect is just a force.

Carry all outputs in typed `PhysicsResult`: pose/scale tracks, spawn descriptions, life ranges, clump membership and constraint-node tracks. Build all new native layers/clip changes with the same single-edit writer. Reuse AM's native shape/text/media creation primitives; no private assets or cloned original UI. Physics studio tools create ordinary native templates/emitters backed by these modules.

Tests: deterministic children/fragments, maximum spawned-body budget, correct birth/death clips, source/template preservation, scale/pivot fidelity, glue membership reset/release, member poses under clump rotation, generated layers undo/redo, save/reopen and preview/bake identity.

## P25 Presets and finished workflow

Extend the versioned setup codec for world/body/joint/behavior tracks and native template references. Add save/load/reset/copy-paste of physics setup and built-in world presets through native controls. Serialize configuration and stable native references, not solver memory. Reject unresolved IDs, future schema versions and nonfinite/oversized payloads without altering the current setup.

Add core `PhysicsTrackSimplifier.kt`: optional iterative value-at-time reduction with explicit position/rotation/scale error bounds, shared retained timestamps and preserved endpoints/impact/birth/death boundaries. Initial reference-style defaults are 0.5 px, 0.5 degrees and 0.5 scale-percent; compare against dense tracks at every original sample and retain dense output on validation failure. Do not reduce the solver's stepping or invent replacement samples.

Integrate native timeline markers for collisions/triggers, constraint visibility, selected-body reset/orientation, and reuse existing AM layer/shape creation and transform tools rather than duplicate the editor. Preserve physics setup through project packaging and ordinary native save/reopen.

Tests: complete setup round-trip, presets, copy/paste ID remapping, missing references, migration/rejection, reset consistency, package import/export and ordinary baked playback without solver startup. This is native workflow parity; it is not support for loading the original Adobe extension or arbitrary AE projects.
