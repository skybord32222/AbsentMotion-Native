# Discovery results used by the programming plan

[Master index](../../PLAN.md) · [Feature map](FEATURES.md) · [First implementation](FIRST_TOOL.md)

Source discovery was performed before this programming plan was revised on 2026-12-05. The earlier analytic falling-rectangle proposal is superseded: it omitted the collision/rotation workflow actually present in MAE.

## Reference identity and limits

The private original archive has SHA-256 `f422f1776b8461c3414c85e5abfb00041ffca5086e42ceb684f7f386059fbb85`. The inspected frontend simulation, animator, application, host-bridge and Matter library files were compared byte-for-byte with their archive members; all matched. The separately supplied decompiled host reference was used for geometry/bake behavior, not assumed to prove decompiler fidelity.

No original application, original script or MAE UI was executed. The optional structured JavaScript graph request timed out without a typed result and was not repeated; no graph-completeness claim is used here. Findings below come from direct source reads and archive-byte checks. Private source, assets and receipts remain outside this public repository.

## What MAE actually does

### Physics and body controls

The frontend uses Matter.js 0.20.0 plus polygon decomposition, not a host-script gravity calculator. It creates interacting rigid bodies, simulates contacts and angular motion, and exports sampled position/rotation tracks. The host imports those tracks; it does not supply the collision solver.

Confirmed controls include dynamic/static/sleeping/kinematic/inactive roles, rectangular/circular/exact/hull collision profiles, geometry padding/chamfer/filtering, per-body density, collision groups/sensors, four world walls, gravity, bounce, friction/static friction, air drag, sleep settings and time scale. Geometry has approximations; it is not a demonstrated exact collider for every rendered layer.

Observed initial world values are gravity `(0, 1)`, gravity scale `1`, restitution `0.6`, friction `0.3`, static friction `0.5`, density `0.001`, air friction `0.01`, time scale `1` and sleep threshold `0.08`. Gravity is multiplied by `0.001` in millisecond-based integration: default acceleration corresponds dimensionally to `1000 px/s²`. Weight is not merely mass: density changes also modify bounce and air resistance. The native material adapter must model that intent rather than add a mass-only slider and call it equivalent.

### Preview, sampling and baking

Recording emits the initial pose, advances on the composition frame grid and subdivides each frame into steps no larger than about `16.667 ms`. Preview, recording and scrubbing use the same ordered operations: drive kinematics, sample world tracks/forces/animators and lifecycle gates, step the solver, enforce constraints. Frame-based time and stable seeds, not wall-clock time, drive procedural behavior.

The frontend also has optional time-based keyframe reduction: independently bound linear-interpolation error in position/rotation/scale, then use a shared union of retained timestamps. Observed tolerances are 0.5 px, 0.5 degrees and 0.5 scale-percent. This is an output optimization, not a different solver.

Baked layer position compensates for the rotated offset between physical center and layer anchor. Rotation includes the starting visual orientation. Static/inactive bodies are not exported as moving tracks; scale-driving behaviors can add scale tracks; spawned/dead bodies and ropes have additional output. The host can duplicate/create a composition and replace existing animation. The native implementation will not blindly copy that destructive replacement policy.

### Features beyond the first delivery

The source implements pin/distance/spring/hinge constraints, chains and segmented ropes; animated/deforming colliders with release modes; sensor/time/collision wake triggers; wind/turbulence and force fields; keyframed world/animator parameters; deterministic scrubbing; project/preset persistence; geometry/studio creation and generated layers.

The stackable behavior catalog contains Force Field, Wiggle, Float, Pulse, Orbit, Swarm, Return Home, Face Motion, Look At, Heartbeat, Inflate, Duplicator, Cell Split, Pop, Crumble and Glue. Several change scale, spawn/remove layers or form physical clumps: they cannot all be represented as a generic position-force callback. [Later programming cohorts](ADVANCED.md) assign their actual output responsibilities.

## AM Text Physics is not the missing general solver

The reviewed Community source is pinned to [f02daa8afe3fcb77e620913bd8cb2704765ef50e](https://github.com/Comett1225/AbsentMotion-Community/tree/f02daa8afe3fcb77e620913bd8cb2704765ef50e/tools/text-physics).

Both its [C implementation](https://github.com/Comett1225/AbsentMotion-Community/blob/f02daa8afe3fcb77e620913bd8cb2704765ef50e/tools/text-physics/wasm/physics.c) and [Rust implementation](https://github.com/Comett1225/AbsentMotion-Community/blob/f02daa8afe3fcb77e620913bd8cb2704765ef50e/tools/text-physics/wasm/rust/src/lib.rs) simulate each bounding box independently against a floor/side walls. They have no body-to-body collision loop, mass/inertia contact solver or joints; spin is not collision-resolved angular dynamics. The [tool wrapper](https://github.com/Comett1225/AbsentMotion-Community/blob/f02daa8afe3fcb77e620913bd8cb2704765ef50e/tools/text-physics/src/main.js) demonstrates selection, bounds, WASM transfer and keyframe calls, but is not a general replacement for MAE physics. Its source buffers cap bodies/frames at 64/600.

Reuse AM editor facilities, not this fall approximation as the new rigid-body backend. Preserve the existing signed tool unchanged.

## Native integration already available

| Finding | Source | Programming consequence |
|---|---|---|
| Current selection and multi-selection already exist | [chosenLayers](../../shared/kotlin/app/absentmotion/editor/EditorActions.kt#L343-L347), [multi-selection UI](../../shared/kotlin/app/absentmotion/ui/editor/StructureUi.kt#L314) | Add a built-in Physics entry; no CEP UI or new selection model. |
| Native display has an unsaved scene override | [previewChange](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L375-L390) | Preview the actual prepared native scene without changing history or disk. |
| Frame start and display sample differ | [editor timing](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L350-L358), [frame grid](../../shared/kotlin/app/absentmotion/model/Scene.kt#L68-L74) | Use native frame-center sample timestamps consistently; initial physics pose is the selected displayed pose. |
| Native transform order and sign are explicit | [LayerMatrix](../../shared/cpp/scene.cpp#L799-L805), [layer accessors](../../shared/kotlin/app/absentmotion/model/Scene.kt#L286-L335) | Preserve pivot/scale, convert clockwise screen rotation to solver coordinates once, compensate center-to-anchor offset. |
| Bounds and local outline queries already exist | [bounds/outline](../../shared/cpp/engine.cpp#L1492-L1523) | First delivery uses explicit box/circle proxies; later contour extraction reuses the renderer's outline instead of an AE geometry adapter. |
| Existing tool writes are whole-property replacement | [MediaTab adapter](../../shared/kotlin/app/absentmotion/ui/editor/MediaTab.kt#L139-L168) | Write a protected native candidate-scene builder, not an alias to tool keyframes. |
| Serialized normalized key times use six decimals | [keyframes](../../shared/kotlin/app/absentmotion/model/Keyframes.kt#L75-L95) | Check ordering/uniqueness and timestamp round-trip after serialization; do not silently deduplicate. |
| Undo grouping is not rollback; save is asynchronous | [edit/history](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L411-L449), [publication](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L565-L594), [save queue](../../shared/kotlin/app/absentmotion/library/SaveQueue.kt#L57-L105) | Prepare once, apply once with explicit result, retain undo/recovery and surface save failures. |

## Backend decision and checked feasibility

Use a built-in Kotlin/JVM core with `org.dyn4j:dyn4j:5.0.2`, [source pin cfce5827c9b7ee32145204ae0bb414bd725f2dab](https://github.com/dyn4j/dyn4j/tree/cfce5827c9b7ee32145204ae0bb414bd725f2dab). Its [source/POM](https://github.com/dyn4j/dyn4j/blob/cfce5827c9b7ee32145204ae0bb414bd725f2dab/pom.xml) declares BSD-3 licensing and no production dependencies. It supports rigid contacts, convex/compound fixtures and joints without another script VM or JNI backend. Add its notices through the existing dependency-notice mechanism when implementing P10.

The Maven JAR is 486543 bytes, SHA-256 `470b480f2079aea3f3883db7e059aadc1a08bbfdf7d7525657f7fd781d7c50e8`; its published checksum matched. Its core class version is Java 6. An archive scan found no AWT/Swing references in 295 ordinary classes and no native libraries. This is portability evidence, not Android runtime acceptance.

An authored isolated Java probe compiled with `javac --release 8` and ran on the host's OpenJDK 27. It passed pair-body collisions, static-floor bounce, contact-induced angular response, finite poses and identical repeated results for its fixed input. Probe-source SHA-256: `171b9c1b7cc84091945a626036dec810aad1c1cbd6a298271cdceb4a6addaf57`. It executed no original MAE code. `jdeps` was unavailable, so the bounded class-reference scan was used instead. The AM app still needs its documented JDK 21 and platform builds.

This selects a native solver, not a Matter.js translation. Contact solving, sleeping, friction and long-run trajectories will differ. Preserve functional controls and documented unit mappings; do not advertise pixel/bit-identical Matter.js output. No native feature is implemented yet, but the next work is programming the specified core, not scheduling another discovery phase.
