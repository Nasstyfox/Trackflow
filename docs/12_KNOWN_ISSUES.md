# 12 — Known Issues

| Item | Type | Severity | Evidence | Status | Next action |
|---|---|---|---|---|---|
| Only template unit/instrumented tests | Technical debt | Medium | `ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt` | Open | Add repository and prediction unit tests |
| Destructive Room migrations | Risk | High for users with data | `PeriodDatabase` `fallbackToDestructiveMigration` | Open | Introduce proper `Migration` classes before further schema changes |
| Limited multi-device conflict handling | Limitation | Medium | Repository upload-then-listen design; README future item | Open | Design merge strategy; consider WorkManager retries |
| Firestore security rules not in repo | Risk | High if misconfigured in Console | No rules file in repository | Open | Document and enforce least-privilege rules in Firebase |
| Google Web Client ID / SHA-1 required per developer | Setup friction | Low | README + `LoginScreen.kt` | Open | Keep setup docs accurate; consider BuildConfig injection |
| `applicationId` is `com.example.trackflow` | Technical debt | Low for production | `app/build.gradle.kts` | Open | Change before public release |
| No measured test coverage | Process gap | Medium | No coverage reports found | Open | Enable coverage task and CI |
| Planned features not started (export, WorkManager, full dark mode) | Incomplete | — | README future list | Planned | Prioritise with owner |

## Confirmed defects

Recent commits (2026-12-22) addressed Daily Log data freshness, delete confirmation, end-before-start validation, and cycle-length recalculation. No additional confirmed open functional defects were verified during the documentation pass.

## Unverified concerns

- Behaviour under prolonged offline queues and very large history sets was not load-tested.
- Exact Firestore billing / quota impact under continuous SnapshotListeners was not measured.

## Workarounds

- For schema experiments, uninstall the app or clear storage to avoid unexpected destructive migration surprises during development.
- For Sign-In issues, re-check SHA-1 fingerprints and Web Client ID first.
