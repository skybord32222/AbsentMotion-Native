# First delivery: native rigid-body simulation and bake

[Master index](../../PLAN.md) · [Completed discovery](DISCOVERY.md) · [Snapshot/edit specification](NATIVE_EDIT_CONTRACT.md) · [Verification](VERIFICATION.md)

## Deliverable

Select native layers, assign dynamic/static roles and box/circle collision proxies, adjust physics, preview real interacting/rotating layers in the native renderer, then bake editable position/rotation keys with one undo. Save/reopen must retain the baked animation and physics setup. This replaces the earlier analytic falling-rectangle proposal.

Initial scope: unparented flat root-scene layers with static transforms, finite positive scales and no unrelated affected position/rotation animation or links/effects. Matching physics-owned tracks can be rebaked/reset using generation markers and saved source fingerprints; manual edits are protected. Multiple bodies and static colliders are required, not a later optional extra. Box/circle proxies are explicitly labeled approximations, not exact paths. Allow starting rotation and pivot offsets through the mapping below. Group editing, 3D/camera transforms, animated geometry and existing affected keys are rejected clearly in this delivery; their implementations are assigned in [ADVANCED.md](ADVANCED.md).

## P10 Core module

Implemented foundation: see [P10 evidence](CORE.md) and the [module README](../../physics-core/README.md). The standalone `physics-core/` uses Kotlin 2.4.21, JDK 21, JVM target 17 and JUnit. From the repository root, `./gradlew -p physics-core test` runs without Android SDK, Compose, Skia or app startup. Production simulation orchestration remains P12.

New core sources under `physics-core/src/main/kotlin/app/absentmotion/physics/`:

- `PhysicsTypes.kt`: immutable `PhysicsInput`, `BodyInput`, `WorldSettings`, `BodyRole`, `CollisionProxy`, `PoseTrack`, `PhysicsResult` and typed validation failures. Stable native layer IDs, frame indices and plain numeric geometry only; no editor objects, XML, file handles or mutable solver instances.
- `PhysicsUnits.kt`: screen-pixel/solver conversion, angle unwrapping and center-to-anchor mapping.
- `PhysicsValidation.kt`: finite/range/shape/count checks; reject an invalid batch rather than silently omit selected bodies.
- `PhysicsSimulation.kt`: the dyn4j adapter described in P12; no plugin names or arbitrary script dispatch.

Pin `org.dyn4j:dyn4j:5.0.2`; include its BSD-3 notice. Wire the module into the root Android settings and [desktop settings](../../pc/settings.gradle.kts), then add project dependencies to [Android](../../android/build.gradle.kts) and [desktop](../../pc/build.gradle.kts). Do not add a new JNI target, JS runtime or modify tool signature checks.

Done: isolated core compiles/tests, dependency notices are included, and neither its configuration nor tests require app/native SDK setup. Full app compilation belongs to P15, not a blocker on writing/test-running this module.

## P12 Solver and sampling

The [production implementation and behavioral evidence](SIMULATION.md) now cover this core pipeline; native editor integration is still separate.

Implement these concrete rules in `PhysicsSimulation.kt` and small `MaterialPolicy.kt` / `PhysicsClock.kt` helpers:

- Use dyn4j `World<Body>` with bodies inserted in stable layer-ID order, fresh world per calculation, convex rectangle/circle fixtures, normal mass for dynamics and infinite mass for static colliders/walls.
- Use 100 screen pixels per solver meter. Solver x is screen x/100; solver y is -screen y/100. Gravity control `(gx, gy)` and multiplier `s` map to `(10*gx*s, -10*gy*s) m/s²`; defaults reproduce the reference's dimensional default of 1000 px/s² downward, not its exact integrator.
- Density/weight ratio `w=1` maps to 10 kg/m² at this scale. Preserve the observed weight intent: effective bounce is clamped `baseBounce/sqrt(w)` and air resistance is `baseDrag/w`. Bounds reject zero/invalid density. Set solver built-in damping to zero. Before each substep of duration `dt` seconds, apply native retention `max(0, 1-(baseDrag/w)*60*dt)` to linear and angular velocities, avoiding double damping; test it across substep counts. This is an explicit native mapping, not an identical Matter integrator claim.
- Implement actual friction/static-friction contact policy; dyn4j's default geometric-mean mixing is not the reference's material policy. Use a named native stiction/sliding policy with tests and minimum pair coefficients; use static friction below 0.02 m/s tangential contact speed and sliding friction above 0.04 m/s, retaining the prior regime between thresholds to avoid chatter. These thresholds are native choices, not recovered MAE constants. Use maximum pair restitution with restitution-velocity cutoff zero. Give internal walls and static obstacles zero restitution so they do not override a dynamic body's configured bounce. Do not expose a knob that the solver ignores or claim numeric equality to Matter contacts.
- Add four independently switchable static world walls. Default all on. Use fixture geometry, not coordinate clamping of moving bodies, so off-center contacts generate angular response.
- Input initial velocities are zero for this delivery. Rotation comes from genuine contacts/inertia, not decorative random spin. No per-body throw/velocity UI is implied by the source inventory.
- Record the true initial pose before stepping. For each output frame, advance simulation by `1/fps * timeScale` seconds, subdividing to steps no larger than 1/60 second. Output keys remain on the unchanged native frame grid. At time scale zero, return identical poses without solver advancement.
- Use one `PoseTrack` result for preview and final bake. Do not implement separate preview/bake stepping algorithms or integrate using elapsed UI time. Check cancellation between substeps; cancelled results cannot be applied.
- Initial native budgets: at most 64 body layers and 601 output samples per body, plus four internal walls. These are explicit first-delivery resource limits, not discovered MAE limits. Reject requests exceeding them rather than truncate tracks.
- Return finite center positions and continuously unwrapped angles. Track rotations across +/-pi so interpolation never spins backward at angle wrapping.

Controls implemented in this delivery: gravity x/y/scale, bounce, sliding/static friction, weight, air resistance, time scale, four wall toggles, dynamic/static role, box/circle proxy and frame range. Sleeping/wake controls, collision groups, wind and procedural stacks are assigned to their later implementations rather than presented as inert controls.

Done: tests cover pair collisions, stacks/static obstacles, off-center angular response, walls, zero gravity, material/weight changes, time scaling, cancellation, limits, reset/replay, first-pose identity and continuous angle output. No constant-gravity-only substitute satisfies P12.

## P14 Native controls and preview

New shared sources: `ui/editor/physics/PhysicsSheet.kt`, `editor/physics/PhysicsController.kt` and `editor/physics/PhysicsSettingsCodec.kt`. Use the existing scene model and selection, not an AE-shaped mirror.

Add a built-in Physics entry to [LayerTools](../../shared/kotlin/app/absentmotion/ui/editor/LayerTools.kt), [multi-selection toolbar](../../shared/kotlin/app/absentmotion/ui/editor/StructureUi.kt#L314) and the [desktop multi-selection controls](../../shared/kotlin/app/absentmotion/ui/editor/desk/DeskMulti.kt). Use `chosenLayers`, not the custom-tool event's single selected ID. The sheet owns a typed settings/body-role list and a bounded frame range; unsupported selections display a reason before calculation.

Controller flow: stop playback/end the current gesture before capturing inputs; snapshot through P11; calculate on `Dispatchers.Default`; validate/build the complete P13 candidate; preview that candidate through the existing `EditorState.previewChange`; Bake commits that same validated candidate. Revalidate source identity and the active editor/controller lifetime after asynchronous work; a closed editor's unchanged old project ID is not sufficient authority to apply. Parameter/selection changes invalidate old results.

Preview must use actual native layers/renderer, not a synthetic replacement canvas. Own the preview override exclusively: refuse another active override, install only the physics-owned function, clear it only if still owned, and restore the original scene on dismissal/cancel/project change. An override receiving a different source scene must not display stale candidates. Preview creates no undo entry and queues no disk save.

Store setup as a versioned `nativePhysics` scene metadata child, using an explicit finite numeric/ID schema, not serialized dyn4j objects. Native scene parsing ignores non-layer metadata and the XML model preserves it. P13 commits setup and keys together; provide Save Setup as a separate explicit native edit when no bake is desired. Ordinary project playback renders baked keys and does not keep the solver running.

Done: one real selected-layer session supports configure, simulate, native preview, cancel/reset, bake and saved setup. Disabled controls explain unsupported inputs; errors do not report success.

## First-delivery completion

P10, P11, P12, P13 and P14 must be implemented and their focused checks pass. P15 then supplies Android arm64/Windows x64 builds and a focused native edit/undo/save/reopen milestone. Model feasibility or source review alone does not complete this feature. Mutation/security-sensitive implementation gets independent exact-commit review before integration.
