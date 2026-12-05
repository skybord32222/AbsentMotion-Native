# Native motion-tools plan

This is the master work index for this fork. Detailed requirements live in the linked documents, not GitHub issues, PR threads or a separate task board. Update this file when work starts, changes scope or is verified.

## Direction

Build MAE-style motion/physics functionality directly into AbsentMotion. Success means useful native tools operating on real projects, not execution of the original Adobe extension. The AE-compatibility experiment is paused and preserved separately; it is not complete and is not the base of this fork.

- Upstream: [AbsentMotion v5.5.0](https://github.com/Comett1225/AbsentMotion/releases/tag/v5.5.0).
- Exact base: `0ce2335980d0018c0334016172515dfcc1a23d70`.
- Working branch: `native/v1`; use focused direct commits, not PRs.
- Targets: Android arm64 and Windows x64 first; preserve inherited platforms.
- Current result: fork/planning foundation only. No native MAE-style feature is implemented or verified yet.

## Work index

| ID | Status | Work and detailed document | Dependency / completion condition |
|---|---|---|---|
| F00 | done | [Clean fork and pinned baseline](docs/native/BASELINE.md) | Exact release base established; Maria untouched; planning links checked. This does not mean the app builds here. |
| P01 | in-progress | [Feature inventory and upstream overlap](docs/native/FEATURES.md) | Private host-reference source assessed; confirm the first-slice gap and frontend settings without requiring the entire catalog before coding. |
| B01 | ready | [Fork baseline verification](docs/native/VERIFICATION.md) | Record actual type/build evidence for this fork; keep unavailable checks explicit. Can proceed alongside P01. |
| N00 | ready | [Native time, coordinates and edit contract](docs/native/NATIVE_EDIT_CONTRACT.md) | Specify sampling, serialized key times, supported transforms and one guarded scene edit before choosing the solver. |
| N01 | blocked | [First complete tool: native gravity bake](docs/native/FIRST_TOOL.md) | First-slice P01 findings, N00 and a usable B01 build baseline; then calculation, controls, undoable native edits and persistence. |
| N02 | planned | [Evidence-selected native expansions](docs/native/FEATURES.md#later-capabilities) | N01 accepted; expand only from the verified inventory, not an invented feature list. |
| C01 | paused | [Compatibility experiment and pivot decision](docs/native/DECISIONS.md#d001-native-features-instead-of-ae-compatibility) | Preserve Maria/research. No compatibility worker, issue triage or acceptance runs under this native plan. |

Statuses: `ready` = can start; `in-progress` = actively being implemented; `blocked` = named prerequisite missing; `planned` = not selected for the current slice; `done` = linked evidence satisfies that row; `paused` = deliberately not pursued. A source change or checked box alone is not proof that a feature works.

## Next action

Start P01 with the existing AM tool/keyframe interfaces and its newly advertised Text Physics tool. Determine what is already reusable, then either confirm the proposed gravity-bake slice or revise its specification here. Do not rebuild an upstream feature blindly or start another scripting compatibility layer.

## Working rules

See [agent workflow](AGENTS.md), [decisions](docs/native/DECISIONS.md) and [verification](docs/native/VERIFICATION.md). Keep the index small: add a focused specification only when its work is concrete. Source/type/build checks come first; use focused native UI checks at meaningful milestones, not repeated original-MAE executions.
