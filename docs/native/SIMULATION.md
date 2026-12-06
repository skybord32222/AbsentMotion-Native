# P12 production simulation

[Master index](../../PLAN.md) · [Core foundation](CORE.md) · [First delivery](FIRST_TOOL.md) · [Verification](VERIFICATION.md)

## Implemented pipeline

[PhysicsSimulation.calculate](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsSimulation.kt) accepts immutable `PhysicsInput` and an optional cancellation predicate. It returns a [typed calculation outcome](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsCalculation.kt): complete immutable tracks, invalid input issues, cancellation, or a numerical/backend failure. No editor/project objects, XML, file writes or app renderer are involved.

Each calculation validates the whole request, creates a fresh dyn4j world and inserts bodies in native layer-ID order. Box/circle proxies have real mass/inertia; static layers and independently enabled top/bottom/left/right walls are infinite-mass fixtures. Static layers are colliders, not output tracks. Dynamic bodies start with zero linear/angular velocity; off-center contact generates rotation rather than an invented spin parameter.

The true initial pose is recorded before stepping. [PhysicsClock](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsClock.kt) advances `timeScale/fps` seconds per output interval, split into equal steps no longer than 1/60 second. Native output frame centers remain unchanged. Time scale zero creates exact constant poses on the complete native frame grid without running the solver. A single-frame request does not advance physics.

Centers are converted at 100 px/m with solver y up. Wrapped angles are accumulated at substep cadence, so multi-turn tracks do not interpolate backward at +/-pi. One immutable dense result is intended for both preview and bake; there is no separate wall-clock preview integrator.

## Material policy and numerical choices

[MaterialPolicy](../../physics-core/src/main/kotlin/app/absentmotion/physics/MaterialPolicy.kt) implements:

- Density `10*weight` kg/m², restitution `clamp(baseBounce/sqrt(weight),0,1)` and per-substep linear/angular retention `clamp(1-baseDrag/weight*60*dt,0,1)`. Built-in damping is zero, preventing double damping.
- Maximum pair restitution and zero restitution-velocity cutoff. Static obstacles and internal walls have zero restitution so they do not override a dynamic body's weight-adjusted bounce.
- Minimum friction mixing, with actual per-contact static/sliding selection from the maximum tangential speed of manifold points. Static below 0.02 m/s, sliding above 0.04 m/s; retain the previous regime between thresholds. Hysteresis is keyed by stable body pair, retained only for active solving contacts and bounded by this delivery's single-fixture body pairs.

The pinned backend still implements the public contact-constraint friction setter, although it marks it deprecated. A narrowly scoped suppression is deliberate: changing whole fixture friction instead would contaminate a body's other contacts. See [pinned API source](https://github.com/dyn4j/dyn4j/blob/cfce5827c9b7ee32145204ae0bb414bd725f2dab/src/main/java/org/dyn4j/dynamics/contact/ContactConstraint.java). The real-contact friction tests verify this exact version. Any backend upgrade must recheck this adapter; compound-fixture support in P20 must extend hysteresis identity appropriately.

Numerical policy is explicit: sleeping disabled for this delivery, dynamic bodies marked for continuous collision detection, 8 velocity/4 position solver iterations, maximum translation 1000 m per substep and maximum integrated rotation pi/2 per substep. Position/velocity/angle finiteness is checked between steps; center positions outside the native 10000000 px budget fail the entire calculation rather than clip output. These are native solver choices, not Matter.js trajectory equivalence.

## Cancellation and failure ownership

Cancellation is checked before work, during body creation, between substeps, during paused-track generation and immediately before returning a complete result. Thread interrupt is honored without clearing it. Caller cancellation/errors propagate rather than masquerade as backend failure. Cancelled/numerically failed calculations expose no partial result, and a later call has a fresh world/material state.

Only known backend argument/arithmetic failures are converted to typed failures; unexpected programming errors are not silently swallowed. Validation rejects invalid requests before allocating a world or unbounded frame list. Existing body/sample/settings limits remain enforced.

## Verification on 2026-12-06

Local JDK 21 / Gradle 9.8.2 / Kotlin 2.4.21 `./gradlew -p physics-core test jar --rerun-tasks` passed. The complete suite now has 54 tests with zero failures/errors/skips, including:

| Coverage | Evidence |
|---|---|
| Contacts, not free-fall approximation | Dynamic-body pair collision versus the single-body trajectory; three-box settling stack; off-center obstacle-induced rotation |
| Walls/material controls | Every wall enabled/disabled independently; real bounce/weight trajectories; real static and sliding friction effects; air/weight response |
| Frames/angles | Initial pose/anchor/orientation, unadvanced single-frame result, exact zero-time-scale poses, time scaling/substeps/native timestamps, actual multi-turn tumbling continuity |
| Determinism/budgets | Equal replay and reordered-selection results; complete 64-body/601-sample results through paused and actual world-stepping paths |
| Failure/cancellation | Invalid batch rejection, position-budget failure, cancellation before/during steps and final publication, cancellation inside a long frame, interruption and caller exception behavior |

Existing foundation validation/unit tests remain in the same suite. Implementation commit `99eea7756b453a7dc5cc82e07eb10c74d9d3e209` passed [core CI run 47631332835](https://github.com/skybord32222/AbsentMotion-Native/actions/runs/47631332835): [Windows](https://github.com/skybord32222/AbsentMotion-Native/actions/runs/47631332835/job/146024326272) and [Linux](https://github.com/skybord32222/AbsentMotion-Native/actions/runs/47631332835/job/146024326457) jobs both completed successfully. This is standalone JVM core CI, not a Windows/Android application build.

An independent exact-commit source review against `c496cf217a13287fe0a2411e02f71de4f57d5f00` found no blocking or other concrete actionable correctness defects in the adapter/types/clock/materials/tests scope. It checked the documented numerical/material/ownership contracts but did not rerun builds/tests; local and hosted execution evidence is recorded separately.

## Still not a completed native feature

P11 must capture actual native layers/geometry. P13 must build and safely publish editable keys/setup with undo and persistence. P14 must connect native controls and real renderer preview. P15 still requires full Android/Windows application builds and a focused native project preview/bake/undo/save/reopen milestone. No original host/frontend code is executed or included.
