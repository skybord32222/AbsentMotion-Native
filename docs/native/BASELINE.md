# Fork baseline

[Master index](../../PLAN.md) · [Verification](VERIFICATION.md)

## Source identity

- Fork: https://github.com/skybord32222/AbsentMotion-Native
- Upstream: https://github.com/Comett1225/AbsentMotion
- Release: [v5.5.0](https://github.com/Comett1225/AbsentMotion/releases/tag/v5.5.0).
- Exact upstream commit: `0ce2335980d0018c0334016172515dfcc1a23d70`.
- Native development branch: `native/v1`, created from that release without Maria commits.

The upstream release advertises published Android/desktop artifacts. That is upstream release evidence, not an independently verified build of this fork. Do not call this baseline build-accepted until P15 has real platform build evidence.

## What stays separate

Maria's `compat/v1` at `1da850544433484356dbdb301049608e5c99474d` and its other branches/unmerged work remain untouched. Its earlier VM probes, private-cache compiler checks and native-read experiments do not establish a native-feature implementation or this new baseline's build status. There is no wholesale cherry-pick of the compatibility stack.

Local checkout storage can reuse the preserved public upstream object store to avoid downloading history twice. Only the pinned upstream history and this fork's own commits are pushed; never mirror unrelated local refs. This local optimization is not a requirement for a normal clone.

## Build and source map

[Upstream build instructions](../BUILD.md) remain authoritative for SDK/JDK/NDK and native dependencies. The [shared layout](../../shared/README.md) identifies common Kotlin/C++ code and platform separation.

Inspected native integration surfaces used by the programming specification:

- [EditorState](../../shared/kotlin/app/absentmotion/editor/EditorState.kt): current project, selection, editor lifecycle and edit machinery.
- [LayerTools](../../shared/kotlin/app/absentmotion/ui/editor/LayerTools.kt): native editor tool entry points.
- [ToolEditor](../../shared/kotlin/app/absentmotion/ui/editor/ToolEditor.kt): button/event wiring for existing tools.
- [MediaTab adapter](../../shared/kotlin/app/absentmotion/ui/editor/MediaTab.kt#L110-L168): actual project/keyframe commit adapter. Whole-list replacement, time clamping/deduplication and lock handling are not safe defaults for a non-destructive native bake.
- [ToolRun](../../shared/kotlin/app/absentmotion/tools/custom/ToolRun.kt): upstream command validation/interface, useful as a reference, not a new MAE execution path.

The [native snapshot/edit specification](NATIVE_EDIT_CONTRACT.md) now defines the frame-center grid, axis/angle/pivot mappings, serialized-time checks and prepared-edit implementation. These are programming tasks, not another discovery prerequisite.

Upstream 5.5.0 includes JavaScript/WASM custom tools and advertises Text Physics. Those are inherited upstream features, not Maria compatibility additions and not yet a verified replacement for MAE's full physics workflow. Preserve tool verification and limits. This fork's first-party native implementation must not disable signatures or add an AE facade to use them.

## Initial environment constraints

The setup host has less than 1 GB free; upstream documents roughly 15 GB for full Android/native dependencies. The sparse checkout includes Android/desktop/Windows source, and the pinned Gradle wrapper/Kotlin compiler were bootstrapped for the isolated core. No Android SDK/Skia installation or app build was performed. Default Java is OpenJDK 27, but an existing OpenJDK 21 installation was found and explicitly selected for the passing P10 build/tests. P15 still requires a suitably provisioned host for full app compilation. See [P10 evidence](CORE.md); resource constraints did not prevent verified SDK-independent programming.
