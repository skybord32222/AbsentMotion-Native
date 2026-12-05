# Native snapshot and guarded bake specification

[Master index](../../PLAN.md) · [Discovery results](DISCOVERY.md) · [First delivery](FIRST_TOOL.md) · [Verification](VERIFICATION.md)

These are concrete implementation rules derived from the inspected AM model/renderer. The remaining work is to implement and test them, not schedule a coordinate/undo discovery phase.

## P11 Snapshot adapter

Create `shared/kotlin/app/absentmotion/editor/physics/PhysicsSnapshot.kt` and `PhysicsGeometry.kt`. Capture an immutable `EditorPhysicsSnapshot` containing editor-instance/lifetime token, project ID, root node identity, focus path, sorted selected layer IDs, selected layer nodes/clip spans, native FPS/frame range and configuration revision. Capture through `EditorState.chosenLayers` on the owner context. Reject read-only state, group focus, parent attributes, hidden/inactive targets, nonflat/3D/camera inputs, nonfinite transforms, nonpositive scales, effects/value links and time-varying affected inputs. Check the entire required clip range, not only the first frame.

For a new setup, each dynamic layer must have no existing position OR rotation keys anywhere, including outside the requested range. The only exception is a verified physics-owned rebake: every affected key carries the stored generation marker and its canonical property fingerprint matches saved setup metadata. In that case use the stored original static pose/proxy, not a pose sampled from the previous simulation. Require unchanged geometry/clip fingerprint and the same frame range; Reset Physics restores the recorded original properties before choosing a different source/range. Manual edits or mixed ownership reject replacement. Static colliders are not baked but must have supported static geometry. Reject the batch if any required target is unsupported, missing or locked; no partial target list or silent skip.

Stop playback and settle the current recording/gesture before snapshot capture. Snapshotting itself changes no project content. While awaiting native bounds on the engine thread, keep the captured source and revalidate root/focus/selection after the reads. If a source change occurs, discard the snapshot.

### Time mapping

The existing [editor timing](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L350-L358) exposes frame-start `timeMs` and frame-center `sampleMs`. Choose the display grid: initial pose at `scene.frameTime(startFrame)`, output timestamps at `scene.frameTime(startFrame + i)`, ending at the explicitly selected inclusive end frame. Use those same timestamps for bounds and native key construction. Do not substitute frame starts or milliseconds measured by a timer.

Simulation advances by exact frame duration `1/fps` between samples; its time scale affects physics, not output timestamps. Validate unique increasing native timestamps and require them inside every affected clip span. No clip clamping or lifetime extension in this delivery. Native value evaluation holds first/last keys outside the baked range; the sheet states that after the range the object stays at its final pose. Existing affected animation is rejected rather than destroyed.

### Geometry and angle mapping

Native [LayerMatrix](../../shared/cpp/scene.cpp#L799-L805) applies translation, stored rotation, skew, scale and negative pivot. [Model accessors](../../shared/kotlin/app/absentmotion/model/Scene.kt#L286-L335) expose public rotation as the negative of stored rotation. Native [world bounds](../../shared/cpp/engine.cpp#L1492-L1500) already include the visible transform.

For explicit Box mode, take the native world bounds at the initial sample: center `C0`, half-width/height and initial position `L0`. Circle mode uses the same center and half of the larger bounds dimension as radius. These are world-aligned collision proxies, even if the original layer starts rotated; disclose that approximation. Initial physical angle is zero, starting visual orientation is retained separately.

Use screen x right/y down. Solver conversion is `(x/100, -y/100)`. If solver angle change is `theta`, screen delta is `-theta`. Save initial world anchor offset `o = L0 - C0`; for each pose reconstruct native location as `C + rotate(-theta, o)` and stored rotation as `initialStoredRotation - degrees(theta)`. Preserve the original scale, pivot and z. Do not add public-rotation negation twice or bake body center directly as layer location. Unwrap the angle before building keys.

Tests: noncenter pivot, offset geometry, starting rotation, scaled box/circle proxy, signed axes, contact-induced spin, no initial visual jump, long rotations across angle wrapping, frame centers/clip edges and stale bounds query. Exact contour geometry/parents are separate programming work, not silently approximated as exact.

## P13 Guarded bake and save

Create `PhysicsBake.kt` as a pure scene-to-scene builder and `PhysicsSettingsCodec.kt` for versioned setup metadata. Use [native keyframes](../../shared/kotlin/app/absentmotion/model/Keyframes.kt#L75-L95), not the [whole-list/clamping tool adapter](../../shared/kotlin/app/absentmotion/ui/editor/MediaTab.kt#L139-L168).

1. Validate every returned layer ID, pose count, finite value, timestamp and affected property against the captured snapshot. Preserve unrelated layers, z, scale, pivot, media, effects and metadata.
2. Build location and stored-rotation key lists with explicit linear interpolation. Normalize each sample as `(sampleMs-layer.startTime)/(layer.endTime-layer.startTime)`. Do not copy AE units or discard duplicate times.
3. Serialize through the actual six-decimal native path, parse it back and verify strict key ordering/uniqueness, the intended integer-millisecond timestamp via `Layer.timeOf`, and finite values. Reject unrepresentable tracks before any edit. Test long clip spans and near-colliding times.
4. Create one complete immutable candidate scene containing all dynamic tracks plus versioned setup metadata. Use the existing `Keyframe.gen` field for a physics generation marker; store original affected properties, initial physical snapshot, clip/geometry fingerprint and canonical generated-property fingerprints. A matching owned rebake replaces only that generation, including restoring a formerly dynamic body's original properties if it becomes static. Reject modified/mixed-owned curves rather than overwrite them. Reset Physics restores recorded original properties/removes that owned setup in one undoable edit. Static colliders keep their original transforms. A pure builder failure creates no history/save operation.
5. Add an internal explicit-result prepared-edit entry point in [EditorState](../../shared/kotlin/app/absentmotion/editor/EditorState.kt#L411-L449). On the owner context it checks expected root/focus/selection/content, look-only/lock/recording/gesture state and cancellation, then uses one native scene/history publication. Return applied, no-op, stale, refused or failure; a void call is not success proof. Integrate existing matte/outline-following rules rather than bypass them.
6. Keep history publication exception-safe: reject before editing where possible and restore the pre-publication history/root state if a synchronous publication failure occurs. Test failure injection and exact prior undo/redo contents. `oneStep` groups history; it is not a substitute for this result/guard path.
7. Clear only the controller's own preview override when applying/dismissing. Success refers to the native edit; disk persistence follows [ProjectSaver](../../shared/kotlin/app/absentmotion/library/SaveQueue.kt#L57-L105). Observe save failure/recovery state and do not claim durable saving before the queue completes. Do not attempt to roll back an otherwise valid edit merely because an asynchronous disk write fails; retain undo and recovery and surface the error.

Atomic application here means one guarded scene/history change, not a database-wide guarantee for asynchronous disk I/O. Undo must restore original scene plus setup, redo must restore the identical candidate, and save/flush/reopen must preserve it. There is no broad project-writer facade or AE command bridge.

Tests: all-or-nothing multi-layer bake, existing keys outside range, owned rebake/reset after save/reopen, modified or mixed-owned curves, geometry/range fingerprint mismatch, dynamic-to-static rebake, missing/locked layer, changed selection/root/focus/configuration, active recording, read-only editor, cancellation, serializer collisions, bad track length, no-op reporting, injected publication failure, save-queue failure/recovery, exact undo/redo and XML setup round-trip. Obtain independent exact-commit review before integrating mutation/history changes.
