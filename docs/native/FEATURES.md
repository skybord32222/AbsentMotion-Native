# Confirmed feature map and implementation ownership

[Master index](../../PLAN.md) · [Discovery results and source receipts](DISCOVERY.md) · [First delivery](FIRST_TOOL.md) · [Later implementations](ADVANCED.md)

Discovery for the programming plan is complete. The original frontend bytes were checked against the archive, the supplied host reference was inspected, AM's native integration points were read and both Community Text Physics backends were inspected. This is a source-backed capability map, not runtime acceptance or proof of every edge case.

## Programming map

| Confirmed capability | Native implementation | Delivery |
|---|---|---|
| Interacting bodies with angular response, static obstacles, world walls | Standalone dyn4j core, collision proxies, frame sampler | P10/P12 |
| Gravity, material/weight controls, friction and drag, time scale | Typed settings, explicit units/material adapter and contact tests | P10/P12 |
| Native layer selection and transformed geometry/pivot | Immutable snapshot adapter using existing selection/bounds and native matrix rules | P11 |
| Preview/reset and position/rotation bake | One simulation result, real native preview override, protected candidate-scene writer | P13/P14 |
| Undo/redo, saved animation and saved physics setup | Single guarded native edit plus existing save/recovery queue | P13/P15 |
| Exact/hull/proxy profiles, compound/concave geometry, padding/chamfer and image-alpha contours | Outline adapter, geometry validation/decomposition, native parent/local conversion | P20 |
| Pins, distance bars, springs, hinges, chains and physical ropes | Native joint editor, dyn4j joints/segments and baked native path visuals | P21 |
| Dynamic/static/sleeping/kinematic/inactive roles, groups/sensors, wake and in/out/release gates | Typed body state machine, native animation sampler and trigger/event pipeline | P22 |
| Moving/scaling/deforming colliders | Sample native keys/contours, moving-surface velocity, preserve source animation | P20/P22 |
| Wind/turbulence, attract/repel fields and facing | Seeded bounded force/torque evaluators | P23 |
| World/behavior parameter keyframes and deterministic scrubbing | Typed linear/hold tracks and replay/cache tied to exact inputs | P23 |
| Wiggle, Float, Pulse, Orbit, Swarm, Return Home, Face Motion, Look At | Native procedural force/torque stack with per-layer seed and schemas | P23 |
| Heartbeat and Inflate | Collider-scale evaluation and native scale tracks | P24 |
| Duplicator/emitter, Cell Split, Pop and Crumble | Stable child templates/IDs, bounded births/deaths/fragments and native layer creation | P24 |
| Glue | Contact-driven clumps/compounds and derived member tracks | P24 |
| Physics studio/template creation, saved projects/presets and setup copy/paste | Reuse AM native creation tools; versioned native setup schema | P24/P25 |
| Optional error-bounded keyframe reduction | Time-based interpolation-error simplifier retaining shared times/endpoints and validating against dense tracks | P25 |

No row is marked implemented merely because its source behavior has been identified. The [master index](../../PLAN.md) tracks actual programming state.

## Native choices versus reference facts

The reference uses Matter.js 0.20.0. The native implementation uses a pinned JVM physics library to avoid another script runtime, not a verbatim solver port. Functional controls and workflow are the target; contact solving, sleep thresholds, numerical tolerances and trajectories will not be bit-identical. Native calibration and tests are programming work with explicit acceptance, not permission to claim equivalence from source inspection.

Initial bounding proxies and flat-root/static-input restrictions are deliberate first-delivery limits. They do not mean the reference lacks exact geometry, animation, joints or other body roles. Those features already have concrete implementation cohorts above. The old analytic free-fall-only milestone is superseded.

## Exclusions

Do not port licensing/activation, Adobe/CEP object models, JSXBIN execution, arbitrary script loading or private original UI/assets. Original-project/plugin execution remains the paused compatibility objective, not a hidden dependency of this native feature plan.
