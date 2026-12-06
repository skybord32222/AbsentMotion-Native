# P10 implementation record

[Master index](../../PLAN.md) · [Core module](../../physics-core/README.md) · [Programming specification](FIRST_TOOL.md) · [Verification](VERIFICATION.md)

## Implemented

The SDK-independent [physics-core module](../../physics-core/build.gradle.kts) now contains:

- [Immutable input/result types](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsTypes.kt): copied/unmodifiable collections, stable layer IDs, frame range, scalar geometry/settings, pose tracks and typed validation issues.
- [Units and pose mapping](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsUnits.kt): pixel/meter and axis conversion, gravity, center-to-anchor offset, stored rotation sign and continuous angle unwrapping.
- [Validation](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsValidation.kt): numeric/geometry/ID/settings/body/sample limits and native timestamp overflow checks. Invalid requests are not partly accepted.
- [Native frame-center clock](../../physics-core/src/main/kotlin/app/absentmotion/physics/PhysicsClock.kt): widened arithmetic, bounded sample lists and native integer-millisecond limits.

The [standalone settings](../../physics-core/settings.gradle.kts) pin Kotlin 2.4.21. The module uses JDK 21, emits JVM 17 classes and pins dyn4j 5.0.2. Its plugin request inherits an existing parent Kotlin classpath rather than requesting a second version; standalone version resolution remains in its own settings. This avoids the included-module unknown-plugin-version failure found during verification.

Both [Android settings](../../settings.gradle.kts) / [dependency declaration](../../android/build.gradle.kts) and [desktop settings](../../pc/settings.gradle.kts) / [dependency declaration](../../pc/build.gradle.kts) now include it. The complete BSD-3 notice is packaged in the core JAR and added to the regenerated app notices. Tool trust settings and the C++/JNI engine are unchanged.

## Local verification on 2026-12-06

| Check | Result | Limits |
|---|---|---|
| Clean standalone `./gradlew -p physics-core clean test jar` | Passed on explicit OpenJDK 21.0.13.1 / Gradle 9.8.2 / Kotlin 2.4.21 | No Android SDK, Compose, Skia or app configuration loaded |
| Model tests | 22 tests, zero failures/errors/skips | Core foundation only; no simulation orchestrator/editor acceptance |
| Included-module/consumer check | Parent buildscript Kotlin-classpath layout passed; downstream Java consumer compiled and linked the core | Mirrors dependency/plugin arrangement, not a complete Android app build |
| Packaged JAR | Classes target version 61 (JVM 17); full dyn4j notice bytes verified in JAR | Not an Android/Windows application artifact |
| Notices | Generator and freshness check passed | Existing notices retained |

The core tests cover defensive copies/unmodifiable results, bad numeric/settings/geometry inputs, duplicate/invalid IDs, body/sample limits, no-dynamic-body rejection, frame arithmetic overflow, frame-center grids for all supported FPS values, axis/pivot/rotation mapping and multi-turn angle continuity. A backend dependency smoke test resolves a real two-body collision without platform libraries; it is not the production simulation adapter.

A dedicated [core-only CI workflow](../../.github/workflows/physics-core.yml) runs these tests on Linux and Windows with JDK 21 and collects reports/JARs. Adding its definition does not itself establish a remote CI pass; record observed runs separately.

## Remaining programming

P12 still implements the production world/material/substep/cancellation adapter and complete pose tracks. P11/P13/P14 still implement native snapshotting, guarded keyframe edits and controls/preview. P15 still supplies full platform compilation and native project undo/save/reopen proof. No Physics tool is declared complete from these module tests.
