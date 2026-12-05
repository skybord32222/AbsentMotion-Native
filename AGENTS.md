# Native fork workflow

The human approved a native-feature pivot on 2026-12-05. The authoritative work queue is [PLAN.md](PLAN.md), with details in [docs/native](docs/native). This fork is not Maria's AE-compatibility project.

## Coordination

- Use indexed Markdown for planning, decisions, progress and verification. Do not create, claim, update or close GitHub issues/PRs for this work. Do not recreate issue leases or a parallel task board.
- Work directly on `native/v1` with focused, non-force commits. Preserve upstream history and other work. No PR is required.
- Read the relevant specification before implementation. Update the master row and verification record when evidence changes; never label planned or merely source-reviewed behavior as working.
- No blanket human approval is required for ordinary implementation inside the agreed native scope. Ask only for consequential product choices, destructive actions or genuinely missing authority.

## Product boundaries

- Implement MAE-style behavior with native editor operations. Do not add an AE object model, CEP host, JSXBIN execution, arbitrary-script bridge or a new plugin runtime.
- Preserve inherited upstream features, tool signatures and safety settings. AM 5.5.0 already has a custom-tool subsystem; its existence is not permission to bypass verification or load the original MAE package.
- Reuse existing editor/keyframe/undo facilities where appropriate. Validate current document/layer identity before applying background results. Partial, stale or cancelled calculations must not mutate projects.
- Keep original MAE packages, decoded source, private captures and research outside this repository. Specifications may describe behavior without copying private code or assets.
- Maria and its unfinished compatibility work are paused, not completed or deleted. Do not cherry-pick that stack wholesale.

## Verification

- Prefer source inspection, pure-model regression checks, Kotlin/C++ type/build checks and focused source review. Do not run broad app/UI/acceptance suites after every change.
- Before declaring a native tool complete, verify its real editor effects, undo/redo and save/reopen at a meaningful milestone. Static checks alone cannot establish those results.
- Obtain independent exact-commit review for security-sensitive or project-mutation/data-loss-critical changes before integration. Keep unavailable platform/runtime evidence explicit.
- Preserve upstream attribution, notices and the comment-free code policy enforced by its checker.
- Run `python3 -B tools/check_native_plan.py` after changing planning documents.
