# 05 — API Documentation

## Status

The application does **not** expose a public or internal HTTP REST/GraphQL API.

It consumes Google/Firebase client SDKs only.

## External services consumed

### Firebase Authentication

- Used via `FirebaseAuth` and `GoogleAuthProvider`.
- Sign-in: ID token from Google Sign-In → `signInWithCredential`.
- Sign-out: `auth.signOut()`.
- Managed by `FirebaseAuthManager`.

### Cloud Firestore

User-scoped collections (see `docs/04_DATABASE.md`):

| Collection path | Operations used |
|---|---|
| `users/{uid}/periods` | `set`, `delete`, `addSnapshotListener` |
| `users/{uid}/symptoms` | `set`, `delete`, `addSnapshotListener` |
| `users/{uid}/moods` | `set`, `delete`, `addSnapshotListener` |
| `users/{uid}/notes` | `set`, `delete`, `addSnapshotListener` |

Document payloads are produced by each entity’s `toMap()` / `fromMap()` helpers.

### Google Sign-In (Play Services Auth)

Used from the login UI to obtain an ID token that is passed to Firebase Auth. The Web Client ID must be configured in `LoginScreen.kt` (not hard-coded in documentation).

## Internal function surface (not network APIs)

`PeriodRepository` exposes Kotlin functions and Flows used by the ViewModel (CRUD, prediction, stats, day details, start/stop sync). These are in-process calls, not network endpoints.

## Error handling and integration behaviour

- Firestore write failures are logged (`TrackFlowSync` tag) or printed; they do not roll back the local Room write.
- Snapshot listener errors are logged; the listener continues or is re-established on next `startSyncing`.
- Auth failures in `signInWithGoogle` are caught and printed; UI login state is not forced on failure.

## Rate limits / provider constraints

Not verified in code. Standard Firebase free-tier / project quotas apply.

## Relevant source files

- `data/FirebaseAuthManager.kt`
- `data/PeriodRepository.kt` (Firestore paths and listeners)
- `ui/LoginScreen.kt` (Google Sign-In configuration site)
