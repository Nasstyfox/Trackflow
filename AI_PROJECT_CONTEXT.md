# AI Project Context — TrackFlow

> Shared AI memory and handover record for this repository only. Read this file at the start of every session. Update it after meaningful work.

## 9.1 Project identity

| Field | Value |
|---|---|
| Project name | TrackFlow |
| Repository | `Nasstyfox/Trackflow` (GitHub) |
| Main / default branch | `master` |
| Active documentation branch | `docs/project-documentation` (created from `v2`) |
| Project type / platform | Android application (Kotlin, Jetpack Compose) |
| Intended users | Individuals tracking menstrual / cycle health on Android (API 26+) |
| Main technologies | Kotlin 2.1, Jetpack Compose, Room 2.6.1, Firebase Auth + Firestore, Navigation Compose |
| Date last verified | 2026-12-23 |

## 9.2 Project objectives and scope

**Problem:** Provide reliable offline-first period and related health tracking with optional cloud backup and simple cycle predictions.

**Main objectives:**
- Local-first logging of periods, symptoms, moods and notes.
- Calendar, history and statistics views.
- Cycle prediction with confidence heuristic.
- Google Sign-In and Firestore sync under the authenticated user.

**In scope (current implementation):** features listed as Implemented in `docs/07_FEATURES_AND_FUNCTIONALITY.md`.

**Out of scope / Planned:** WorkManager robust sync, advanced conflict resolution, PDF/CSV export, full dark mode (see README and docs/07).

**Owner-confirmed constraints:** None recorded beyond what is enforced by the codebase (package name, Firebase setup requirements).

## 9.3 Architecture and technical overview

MVVM + Repository; Room is UI source of truth; Firestore used for user-scoped sync.

See `docs/03_ARCHITECTURE.md` and diagrams under `docs/diagrams/`.

Key modules:
- UI: `MainActivity`, Compose screens under `ui/`
- ViewModel: `PeriodViewModel`
- Data: `PeriodRepository`, Room entities/DAOs, `FirebaseAuthManager`

## 9.4 Features and implementation status

| Feature | Status | Evidence / source files | Notes |
|---|---|---|---|
| Google Sign-In | Implemented | `LoginScreen.kt`, `FirebaseAuthManager.kt` | Needs Firebase config |
| Offline period CRUD | Implemented | `PeriodRepository`, Room | Cycle lengths recalculated |
| Symptoms / moods / notes | Implemented | DAOs + Daily Log | |
| Calendar + daily log | Implemented | `CalendarScreen`, `DailyLogScreen` | |
| History + statistics | Implemented | corresponding screens + repository math | |
| Predictions | Implemented | `getPrediction` | Heuristic confidence |
| Firestore sync | Implemented | `startSyncing` listeners | Local upload first |
| WorkManager sync | Planned | README | |
| Conflict resolution | Not implemented | README | |
| Export | Planned | README | |
| Domain unit tests | Not implemented | only example tests | |

## 9.5 Confirmed requirements and decisions

| Date | Decision / requirement | Owner confirmation or source | Implementation implications |
|---|---|---|---|
| — | No formal requirements recorded in SimFusion | `get_all_requirements` empty | Treat README + code as current product definition until owner confirms otherwise |

## 9.6 Current progress

| Workstream | Status | Latest evidence | Next action |
|---|---|---|
| Core tracking features | Implemented | App source + recent polish commits | Maintain; add tests |
| UI polish | In Progress | Commits 2026-12-22 rounds 1–3 | Continue as owner directs |
| Documentation standard | In Progress | This migration on `docs/project-documentation` | Owner review → commit/merge |
| Automated tests | Not implemented | Example tests only | Add repository/prediction tests |
| Production release config | Not configured | No signing / Play pipeline | When owner ready |

## 9.7 Known issues, risks and technical debt

See also `docs/12_KNOWN_ISSUES.md`.

| Item | Type | Severity | Evidence | Status | Next action |
|---|---|---|---|---|---|
| Destructive Room migrations | Risk | High | `PeriodDatabase` | Open | Real migrations |
| Thin test suite | Technical debt | Medium | Example tests only | Open | Unit tests for repository |
| Firestore rules external | Risk | High | Not in repo | Open | Document + set least privilege |
| Sync conflict model | Limitation | Medium | Design | Open | Product decision |

## 9.8 Open questions and blockers

| Question / blocker | Why it matters | Information needed from owner | Status |
|---|---|---|---|
| Preferred package / applicationId for any public release? | Store identity | Confirm or change `com.example.trackflow` | Open |
| Target Firebase project & rule set for production? | Security | Project ID / rule policy | Open |
| Priority order for Planned features? | Roadmap | Ranking of WorkManager / export / dark mode / tests | Open |
| Should documentation branch be merged to `v2` or `master`? | Git workflow | Explicit approval after review | Open |

## 9.9 Development conventions and safeguards

- Offline-first: write Room before relying on network.
- Do not commit secrets (`google-services.json` production values, keystores, Web Client secrets beyond the normal client ID pattern).
- Prefer updating cycle lengths centrally via `recalculateCycleLengths`.
- Documentation structure follows the Universal AI Project Documentation & Continuity Standard.
- No commit/push/merge without explicit owner approval.

## 9.10 Current session handover

| Field | Value |
|---|---|
| Date | 2026-12-23 |
| Branch | `docs/project-documentation` |
| Head (start of session) | `65e32dd33960c008367d7d8f95ac60510e34ba18` (v2 tip when branch created) |
| Working tree | Documentation files added; not committed |
| Current task | Apply documentation standard; organise existing docs |
| Files affected | `AGENTS.md`, `AI_PROJECT_CONTEXT.md`, `README.md` (update), `docs/01`–`12_*.md`; diagrams retained |
| Tests run | None |
| Remaining work | Owner review of generated docs; optional README polish; commit only after approval |
| Recommended next step | Review diff in Git tab; request changes or approve commit |

## 9.11 Activity log

| Date | AI model / contributor | Investigation or work performed | Files / diagrams affected | Tests / verification | Decisions / remaining issues |
|---|---|---|---|---|---|
| 2026-12-23 | Grok (documentation session) | Inspected repo structure, Gradle versions, entities, repository sync, UI entry points, existing `docs/diagrams`, git history; created standard documentation set on branch `docs/project-documentation` | Created AGENTS.md, AI_PROJECT_CONTEXT.md, docs/01–12; README update pending in same session | No automated tests executed | Awaiting owner review before commit |
