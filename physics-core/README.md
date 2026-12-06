# Native physics core

SDK-independent Kotlin/JVM simulation core for AbsentMotion's built-in physics tool. It contains immutable request/result values, validation, screen/solver and pivot conversion, native frame timing, a production dyn4j world/material/substep adapter and continuous angle tracks. Native editor integration remains to be implemented; this core alone is not a completed Physics tool.

From the repository root, with JDK 21 selected, run:

```sh
./gradlew -p physics-core test
./gradlew -p physics-core jar
```

The standalone settings load no Android/Compose/Skia project. Both app settings include this module as `:physics-core`; generated classes target JVM 17. The backend is pinned to `org.dyn4j:dyn4j:5.0.2`. Its complete BSD-3 notice is in `src/main/resources/META-INF/LICENSE-dyn4j.txt`, the core JAR and the app's generated notices.

## Contract

- `PhysicsInput`, `PoseTrack`, `PhysicsResult` and validation results defensively copy collections and expose unmodifiable lists. Nested values contain only immutable scalar/vector/enum data.
- `PhysicsSimulation.calculate(input, isCancelled)` validates internally and returns `PhysicsCalculation.Complete`, `InvalidInput`, `Cancelled` or `Failed`. Invalid input issues carry code/field/layer identity; failures never expose partial tracks. Caller cancellation/errors propagate. Direct utility methods also reject nonfinite/overflowing conversions.
- Frames use native display centers, not frame starts: `floor((2*frame+1)*500/fps)` milliseconds. Arithmetic is widened before multiplication and native `Int` timestamp overflow is rejected.
- Screen x points right/y down. Solver coordinates use 100 px/m and y up. `layerPose` rotates the world-space anchor offset and converts the stored rotation sign exactly once.
- `AngleUnwrapper` consumes wrapped solver angles in [-pi, pi] at substep cadence; consecutive physical advances must remain below pi. It accumulates continuous rotation without changing state on invalid input.

## Initial limits

These are explicit native API limits, not claims about MAE: 64 bodies, 601 samples, FPS 1–240, world dimensions 1–1000000 px, absolute positions/offsets up to 10000000 px, proxy half-extents/radius 0.5–100000 px, weight 0.01–100, initial stored rotation within +/-1000000 degrees. Gravity components are -3–3, multiplier 0–5, restitution/friction 0–1, air resistance 0–0.1 and time scale 0–3. A simulation request requires at least one dynamic body; setup-only editing does not use this request path.

The simulation suite tests real pair contacts, stacks, contact-generated rotation, each wall, real material effects, exact initial/paused poses, time scaling, deterministic replay, complete budget-bound tracks and cancellation/failures. The foundation tests cover numeric/geometry/ID limits, immutable values, unit/pivot/angle conversion and timestamp overflow. See [production adapter and numerical policy](../docs/native/SIMULATION.md), including the deliberately pinned per-contact friction API. Model/backend success is not native editor or platform application acceptance.

See [programming plan](../PLAN.md), [first delivery](../docs/native/FIRST_TOOL.md) and [native snapshot/edit specification](../docs/native/NATIVE_EDIT_CONTRACT.md).
