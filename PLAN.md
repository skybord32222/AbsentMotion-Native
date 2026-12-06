# Native motion-tools programming plan

This is the master work index. Requirements, programming steps and evidence live in the linked Markdown documents, not GitHub issues, PR threads or a parallel task board.

## Direction and current result

Implement MAE-style physics/motion directly in AbsentMotion's native editor. Do not execute the original Adobe extension. Maria and its unfinished compatibility objective are paused and preserved, not completed or used as this fork's base.

Base: [AM v5.5.0](https://github.com/Comett1225/AbsentMotion/releases/tag/v5.5.0), commit `0ce2335980d0018c0334016172515dfcc1a23d70`. Branch: `native/v1`, focused direct commits. Initial delivery targets: Android arm64 and Windows x64.

**Discovery is done for this programming plan.** [Results](docs/native/DISCOVERY.md) establish the original collision/rotation workflow, AM's reusable native interfaces and a checked native solver choice. The earlier analytic falling-rectangle milestone was insufficient and is superseded. P10's foundation and P12's production simulation are implemented/tested in the standalone core; no complete native editor feature or full app build is claimed yet.

First deliverable: selected native layers physically collide/rotate against each other and static obstacles, preview through AM's renderer, and bake editable position/rotation keys with undo and persistence. Use built-in Kotlin/JVM code and dyn4j, not another JS/AE compatibility runtime.

## Work index

| ID | Status | Programming work | Dependency / completion condition |
|---|---|---|---|
| F00 | done | [Clean fork and baseline pin](docs/native/BASELINE.md) | Fork established; Maria preserved; does not imply app build acceptance. |
| D00 | done | [Source discovery and solver feasibility](docs/native/DISCOVERY.md) | Archive-matched frontend, host reference, Community C/Rust source, native integration and authored solver probe checked. |
| P10 | done | [Standalone physics core, types, units and dependency](docs/native/CORE.md) | Clean JDK 21 build, 22 tests, included-module consumer, JVM 17 JAR and notices verified; not a completed app feature. |
| P11 | ready | [Native selection and immutable geometry snapshots](docs/native/NATIVE_EDIT_CONTRACT.md#p11-snapshot-adapter) | P10 types; implement known frame/pivot/sign mappings and explicit input guards. |
| P12 | done | [Rigid-body solver, materials and frame sampling](docs/native/SIMULATION.md) | Production world/contact/material/substep/cancellation adapter and 54 passing core tests; editor integration remains separate. |
| P13 | planned | [Protected keyframe builder, undo and saved setup](docs/native/NATIVE_EDIT_CONTRACT.md#p13-guarded-bake-and-save) | P10/P11 types; pure candidate builder, serialized-time validation, guarded result and history/save tests. |
| P14 | planned | [Native Physics controls and real-scene preview](docs/native/FIRST_TOOL.md#p14-native-controls-and-preview) | P11/P12/P13; one result drives preview and final bake; no new renderer/runtime. |
| P15 | planned | [Build and accept the first complete feature](docs/native/VERIFICATION.md#p15-completion-checks) | Core/edit tests, Android/Windows builds and focused real-project preview/bake/undo/save/reopen. |
| P20 | planned | [Contour, compound, alpha and parent geometry](docs/native/ADVANCED.md#p20-geometry-and-transform-support) | First delivery; extend explicit proxies using native outlines/decomposition and native transforms. |
| P21 | planned | [Pins, springs, hinges, chains and physical ropes](docs/native/ADVANCED.md#p21-constraints-and-ropes) | First delivery; typed joints plus baked native constraint/rope visuals. |
| P22 | planned | [Kinematics, deforming colliders and triggers](docs/native/ADVANCED.md#p22-kinematics-and-lifecycle-gates) | Core/edit pipeline; native animation sampling, sensors/wake/in-out/release and non-destructive animated-source bake. |
| P23 | planned | [World tracks, wind, forces and motion behaviors](docs/native/ADVANCED.md#p23-world-timeline-and-force-behaviors) | Core; seeded force/torque stacks, parameter tracks and deterministic scrub replay. |
| P24 | planned | [Scale, spawn/death, emitters and glue clumps](docs/native/ADVANCED.md#p24-scale-spawning-and-clumps) | Typed result/writer extended for scale, child layers, lifetimes and compound membership. |
| P25 | planned | [Presets and finished native workflow](docs/native/ADVANCED.md#p25-presets-and-finished-workflow) | Versioned full setup, ID-safe copy/paste, reset, packaging and native tool integration. |
| C01 | paused | [Original compatibility experiment](docs/native/DECISIONS.md#d001-native-features-instead-of-ae-compatibility) | Preserve Maria/research; no compatibility worker or issue triage under this native plan. |

Statuses: `ready` = start coding; `in-progress` = implementation active; `planned` = sequenced coding work; `blocked` = concrete missing prerequisite; `done` = linked evidence satisfies that row; `paused` = deliberately not pursued. Discovery completion is not product completion.

## Next commit

Implement P11's immutable native selection/geometry snapshot adapter using the tested core types/mappings. Then build P13's protected keyframe/setup edit and P14's native controls/preview. Do not add another discovery/scope milestone or call solver tests a finished Physics tool. Full app builds and editor acceptance remain P15.

## Supporting documents

[Confirmed feature ownership](docs/native/FEATURES.md) · [Decisions](docs/native/DECISIONS.md) · [Verification](docs/native/VERIFICATION.md) · [Agent workflow](AGENTS.md).

Use source/model/type/build checks first and focused native UI checks at meaningful milestones. Keep original code/assets private. Native solver trajectories are not advertised as bit-identical to Matter.js; see the recorded backend decision and acceptance scope.
