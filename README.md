# TrackFlow 🩸📱

TrackFlow is a modern, offline-first period and health tracking Android application built with Jetpack Compose. It features local data persistence with Room, real-time cloud synchronisation with Firebase, and predictive analytics for cycle tracking.

## Purpose and objectives

Help users log menstrual periods, symptoms, moods and notes with full offline capability, optional cloud backup via Firebase, calendar visualisation, history, statistics and cycle predictions.

## Main features

- **Offline-first architecture** — Room is the single source of truth; the app works without network.
- **Real-time cloud sync** — Firestore backup and restore under the signed-in Google account.
- **Google Authentication** — Firebase Auth + Google Sign-In.
- **Cycle predictions** — Average cycle/duration with confidence based on history variance.
- **Detailed logging** — Periods, symptoms (intensity), moods, notes.
- **Calendar & statistics** — Visual cycle view and aggregate metrics.

See `docs/07_FEATURES_AND_FUNCTIONALITY.md` for status of each feature.

## Technology stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.1 |
| UI | Jetpack Compose (BOM 2024.11.00), Material 3 |
| Local DB | Room 2.6.1 |
| Cloud | Firebase Auth + Firestore (BOM 33.1.2) |
| Architecture | MVVM + Repository |
| Async | Kotlin Coroutines & Flow |
| Min / target SDK | 26 / 35 |

Full detail: `docs/02_TECH_STACK.md`.

## Architecture overview

1. UI observes Room via `StateFlow`.
2. Writes go to Room immediately.
3. `PeriodRepository` pushes changes to Firestore and listens for remote updates that are written back into Room.

Diagrams (SimFusion exports): `docs/diagrams/`.
Architecture write-up: `docs/03_ARCHITECTURE.md`.

## Database

- Local: Room database `period_database` (entities: periods, symptoms, moods, notes).
- Remote: Firestore `users/{uid}/{periods|symptoms|moods|notes}`.

Details: `docs/04_DATABASE.md`.

## API and external integrations

No custom HTTP API. Integrates with Firebase Authentication, Cloud Firestore and Google Sign-In only. See `docs/05_API_DOCUMENTATION.md`.

## Installation and setup

1. Clone: `git clone https://github.com/Nasstyfox/Trackflow.git`
2. Open in Android Studio and sync Gradle.
3. Add your own `app/google-services.json` (Firebase project, package `com.example.trackflow`).
4. Enable Google sign-in and Firestore in the Firebase Console; register SHA-1 fingerprints.
5. Set the Google Web Client ID in `LoginScreen.kt`.
6. Run on a device/emulator (API 26+).

Full instructions and troubleshooting: `docs/06_SETUP_AND_INSTALLATION.md`.

## How to run

```bash
./gradlew :app:installDebug
```

Or use the Android Studio Run configuration for the `app` module.

## Testing

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

Currently only template example tests are present. See `docs/09_TESTING.md`.

## Current development status

Core tracking, sync, prediction and main screens are implemented. Recent work focused on UI polish and bug fixes (Dec 2026). Documentation was reorganised to the project standard on branch `docs/project-documentation`.

Known issues and planned work: `docs/12_KNOWN_ISSUES.md`, `docs/11_CHANGELOG.md`.

## Documentation

| Document | Description |
|---|---|
| [AI_PROJECT_CONTEXT.md](AI_PROJECT_CONTEXT.md) | AI handover / shared project memory |
| [AGENTS.md](AGENTS.md) | Instructions for AI coding agents |
| [docs/01_PROJECT_OVERVIEW.md](docs/01_PROJECT_OVERVIEW.md) | Purpose, scope, status |
| [docs/02_TECH_STACK.md](docs/02_TECH_STACK.md) | Languages, libraries, versions |
| [docs/03_ARCHITECTURE.md](docs/03_ARCHITECTURE.md) | Layers, flows, components |
| [docs/04_DATABASE.md](docs/04_DATABASE.md) | Room + Firestore schema |
| [docs/05_API_DOCUMENTATION.md](docs/05_API_DOCUMENTATION.md) | External integrations |
| [docs/06_SETUP_AND_INSTALLATION.md](docs/06_SETUP_AND_INSTALLATION.md) | Setup guide |
| [docs/07_FEATURES_AND_FUNCTIONALITY.md](docs/07_FEATURES_AND_FUNCTIONALITY.md) | Feature status |
| [docs/08_SECURITY.md](docs/08_SECURITY.md) | Auth, data protection |
| [docs/09_TESTING.md](docs/09_TESTING.md) | Test strategy |
| [docs/10_DEPLOYMENT.md](docs/10_DEPLOYMENT.md) | Release notes |
| [docs/11_CHANGELOG.md](docs/11_CHANGELOG.md) | History |
| [docs/12_KNOWN_ISSUES.md](docs/12_KNOWN_ISSUES.md) | Issues and debt |
| [docs/diagrams/](docs/diagrams/) | Architecture / UML / ERD exports |

## Future improvements

- [ ] WorkManager for robust background sync and retry
- [ ] Conflict resolution for overlapping offline edits
- [ ] Export data to PDF/CSV
- [ ] Dark mode support and dynamic colours
