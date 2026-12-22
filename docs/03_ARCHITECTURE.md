# 03 — Architecture

## Architecture style

**MVVM + Repository**, offline-first with hybrid local/cloud persistence.

- Room database is the single source of truth observed by the UI via Kotlin `Flow` / `StateFlow`.
- User actions write to Room immediately.
- `PeriodRepository` pushes changes to Firebase Firestore asynchronously and listens for remote changes that are written back into Room.

## Main application layers

```
┌─────────────────────────────────────────────────────────┐
│  UI Layer (Jetpack Compose)                             │
│  MainActivity, screens, dialogs, theme                  │
├─────────────────────────────────────────────────────────┤
│  Presentation (ViewModel)                               │
│  PeriodViewModel + PeriodViewModelFactory               │
├─────────────────────────────────────────────────────────┤
│  Domain / Data access                                   │
│  PeriodRepository (prediction, stats, CRUD, sync)       │
├─────────────────────────────────────────────────────────┤
│  Local persistence          │  Remote services          │
│  Room (PeriodDatabase,      │  Firebase Auth            │
│  entities, DAOs)            │  Firestore                │
│                             │  Google Sign-In           │
└─────────────────────────────────────────────────────────┘
```

## Modules and component responsibilities

| Component | Location | Responsibility |
|---|---|---|
| `MainActivity` | `MainActivity.kt` | Entry point, Compose host, login gate, bottom navigation |
| Screens | `ui/*Screen.kt` | Home, Calendar, History, Statistics, Daily Log, Login |
| `AddEditPeriodDialog` | `ui/` | Create / edit period entries |
| `PeriodViewModel` | `ui/` | Exposes state flows, handles user intents, auth |
| `PeriodRepository` | `data/` | CRUD, cycle recalculation, prediction, stats, Firestore sync |
| Entities | `data/*Entry.kt` | Room entities + Firestore map conversion |
| DAOs | `data/*Dao.kt` | Room data-access objects |
| `PeriodDatabase` | `data/` | Room database definition (version 3) |
| `FirebaseAuthManager` | `data/` | Thin wrapper around Firebase Auth / Google credential |
| Theme | `ui/theme/` | Colors, typography, Material theme |

## Important data and control flows

### Authentication flow
1. User not logged in → `LoginScreen` shown.
2. Google Sign-In produces an ID token.
3. `PeriodViewModel.signInWithGoogle` → `FirebaseAuthManager` → Firebase Auth.
4. On success, `startSyncing()` is called on the repository.

### Write path (example: add period)
1. UI → ViewModel → Repository `insertPeriod`.
2. Duration calculated; entity written to Room.
3. Cycle lengths recalculated for affected periods and written locally.
4. Changed records uploaded to Firestore (`users/{uid}/periods/{id}`).

### Read / observation path
- UI collects `StateFlow`s derived from Room DAOs (`getAllPeriods`, etc.).
- Firestore SnapshotListeners write remote changes into Room; the Flow emissions update the UI automatically.

### Prediction & statistics
- Computed in `PeriodRepository` from the list of periods (average cycle, duration, confidence based on sample size and standard deviation).

## External system boundaries

- **Firebase Auth / Google Sign-In** — identity only.
- **Firestore** — user-scoped collections: `users/{uid}/periods|symptoms|moods|notes`.
- No custom backend API is exposed or consumed.

## Relevant diagrams

Diagrams are maintained in the SimFusion project and snapshotted under `docs/diagrams/`:

- TrackFlow System Context (C4)
- TrackFlow Containers / Container Diagram (C4)
- TrackFlow System Architecture
- TrackFlow Use Cases (UML)
- Add Period Sequence (UML Sequence)
- Log Symptoms Activity (UML Activity)
- TrackFlow Room Database Schema (ERD)
- TrackFlow Screen Navigation

See `docs/diagrams/README.md` for export/snapshot conventions.

## Source-file references

- Entry & navigation: `app/src/main/java/com/example/trackflow/MainActivity.kt`
- ViewModel: `app/src/main/java/com/example/trackflow/ui/PeriodViewModel.kt`
- Repository & sync: `app/src/main/java/com/example/trackflow/data/PeriodRepository.kt`
- Database: `app/src/main/java/com/example/trackflow/data/PeriodDatabase.kt`
