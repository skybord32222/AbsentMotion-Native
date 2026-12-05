# Verification and evidence

[Master index](../../PLAN.md) · [Baseline](BASELINE.md) · [First tool](FIRST_TOOL.md)

## Evidence policy

Prefer cheap, informative checks: source inspection, pure-model regression tests, syntax/type checks, platform builds and independent source review. Do not repeatedly execute the original MAE package or a broad UI suite. This native plan does not require the original extension to execute.

No runtime result follows from static review or a successful compiler. Mark every unexecuted check as pending/unavailable. A passing upstream release or a check in Maria is not proof of a build or feature in this fork. Record the exact commit, command/environment, result and limitations for meaningful checks.

## B01 Baseline acceptance

Before implementing project mutations:

- Audit the pinned build scripts and platform requirements; confirm the necessary source/submodules are present on the selected build host.
- Record actual Kotlin/native compilation for Android arm64 and Windows x64, or document the exact remaining blocker. Do not install a multi-GB toolchain onto the space-constrained setup host.
- Identify existing baseline failures separately from new regressions. Never suppress a failing requirement simply to obtain green output.
- Inspect the current native project/undo/keyframe API and upstream Text Physics/tool overlap before claiming that a usable mutation path exists.

A hosted build may be used when resources are available, without GitHub issue/PR coordination. Avoid enabling automatic full builds/release jobs accidentally; examine inherited workflow triggers before dispatch. No fork installer, signing identity or release process has been verified yet.

## N01 Verification ladder

1. Pure calculation: deterministic frame sampling, gravity/settings behavior, time/coordinate conversion, finite-value/range limits and cancellation.
2. Edit boundary: selected-layer identity/revision checks, unsupported input, existing-key protection, all-or-nothing application and undo snapshot integrity.
3. Platform compile: shared Kotlin and relevant native code for the initial targets.
4. Focused native milestone: actual keyframes, undo/redo, save/reopen and scrubbing on a real project. Use the smallest check that establishes the claim; do not call a source-only demo acceptance.

Independent exact-commit review is required for mutation/data-loss and security-sensitive changes before integrating them. Review of code is not automatic approval of later runtime evidence.

## Planning check

Run `python3 -B tools/check_native_plan.py` after editing the master index or native planning documents. It verifies the linked local files/anchors and rejects issue/PR coordination links and private-research paths in those documents. It does not fetch URLs, build the app or validate feature behavior.

## Current record

| Area | State | Scope |
|---|---|---|
| Upstream source identity | established | v5.5.0 / `0ce2335980d0018c0334016172515dfcc1a23d70` |
| Fresh native branch | established | Clean upstream descendant, not Maria's compatibility history |
| Planning-link and whitespace checks | passed for setup | 8 indexed documents, 44 links, 7 work rows; checker syntax, six negative checker cases and `git diff --check` passed; no URLs fetched |
| Fork Android/Windows compilation | not run | Build host/toolchains and baseline audit still required |
| Native MAE-style calculation/UI/bake | not implemented | No tool result or feature-parity acceptance claimed |
| Native undo/persistence milestone | not run | Required when N01 implementation is ready |

Append bounded verification records as implementation proceeds; keep links to detailed logs where useful without copying private captures or original source into Git.
