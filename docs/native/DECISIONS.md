# Native fork decisions

[Master index](../../PLAN.md) · [Baseline](BASELINE.md)

## D001 Native features instead of AE compatibility

Status: approved direction by the human on 2026-12-05.

Deliver the useful MAE-style functionality in AbsentMotion rather than make the original Adobe extension execute. The human explicitly approved pausing the compatibility layer and starting a fresh AM fork. Preserve Maria/research, do not delete or mark its unfinished objective complete.

Consequences:

- No new AE API emulation, CEP renderer, JSXBIN execution pipeline or QuickJS worker under this plan.
- Native calculations and real editor/keyframe operations replace compatibility infrastructure. A port must actually calculate/apply its result, not return mocked success to original function names.
- Feature parity is checked from behavior and real native project outcomes. Original-package execution is not an acceptance criterion for this fork.
- Original packages, decoded source and private captures remain outside Git. Do not transplant private source/assets into this public fork.

## D002 Markdown is the work tracker

Status: approved by the human on 2026-12-05.

[PLAN.md](../../PLAN.md) is the master list, linking focused specifications, decisions and verification evidence. Stop GitHub issue/PR coordination. Leave old issue history unchanged; do not close it as successful or migrate its claims/leases into the new plan. Do not introduce a parallel task-board source of truth.

Keep work small and outcome-based. Record only actual completion evidence. New subdocuments should describe concrete work, not recreate dozens of speculative tickets.

## D003 Release pin and platform focus

Status: selected setup baseline; fork build proof pending B01.

Start from upstream 5.5.0 at `0ce2335980d0018c0334016172515dfcc1a23d70`, not the older Maria baseline. Android arm64 and Windows x64 are the first delivery targets. Preserve shared code portability and inherited other platforms; do not claim their verification from these two targets.

Newer upstream versions require a deliberate rebase/merge with recorded source/build impact, not an automatic moving dependency. Fork release/installers/signing/branding are not established by the upstream release badge.

## D004 Native integration and reuse policy

Status: selected implementation direction; exact solver and integration design pending P01.

First inspect AM 5.5.0's keyframe, undo and existing tool facilities, including the advertised Text Physics overlap. Prefer a first-party compiled native tool and existing editor APIs. Do not remove or weaken the inherited JavaScript/WASM tool subsystem or trust checks merely because this fork is native-focused.

Reuse Maria work only after identifying an independently useful native/editor change, reviewing its dependencies against 5.5.0 and verifying it here. No compatibility package/bridge/runtime code is assumed necessary. No claim of bit-identical Matter.js trajectories or complete MAE feature coverage is made before inventory and behavioral acceptance are specified.

Independent source review remains required for security or project-corruption risks; it is not a requirement to ask the human to approve every ordinary coding step. Ask for a genuinely consequential product/behavior choice when source/reference inspection cannot resolve it.
