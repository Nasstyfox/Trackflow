# 02 — Technology Stack

All versions below are taken from the repository configuration files (`gradle/libs.versions.toml`, root and app `build.gradle.kts`).

## Languages

| Technology | Version / notes |
|---|---|
| Kotlin | 2.1.0 |
| Java compatibility | 11 (source & target) |

## UI Framework

| Technology | Version / notes |
|---|---|
| Jetpack Compose BOM | 2024.11.00 |
| Compose UI / Material3 | via BOM |
| Navigation Compose | 2.8.4 |
| Activity Compose | 1.9.3 |
| Lifecycle Runtime KTX | 2.8.7 |

## Local persistence

| Technology | Version / notes |
|---|---|
| Room (runtime + ktx) | 2.6.1 |
| Room compiler (KSP) | 2.6.1 |
| KSP | 2.1.0-1.0.29 |

## Cloud & authentication

| Technology | Version / notes |
|---|---|
| Firebase BOM | 33.1.2 |
| Firebase Auth KTX | via BOM |
| Firebase Firestore KTX | via BOM |
| Google Play Services Auth | 21.2.0 |
| Google Services Gradle plugin | 4.4.2 |
| Kotlinx Coroutines Play Services | 1.8.1 |

## Build & Android

| Technology | Version / notes |
|---|---|
| Android Gradle Plugin (AGP) | 8.7.3 |
| compileSdk / targetSdk | 35 |
| minSdk | 26 |
| Gradle version catalogue | `gradle/libs.versions.toml` |

## Testing

| Technology | Version / notes |
|---|---|
| JUnit | 4.13.2 |
| AndroidX JUnit | 1.2.1 |
| Espresso Core | 3.6.1 |
| Compose UI Test JUnit4 | via BOM |

## Architecture pattern

MVVM + Repository pattern.

- **View / UI:** Jetpack Compose screens and dialogs under `ui/`.
- **ViewModel:** `PeriodViewModel` (+ factory).
- **Repository:** `PeriodRepository` (orchestrates Room DAOs and Firestore).
- **Data layer:** Room entities, DAOs, `PeriodDatabase`, `FirebaseAuthManager`.

## Package managers / dependency management

Gradle with Version Catalog (`libs.versions.toml`).

## External platforms and services

- Google Firebase (Authentication + Firestore).
- Google Sign-In.

No other external HTTP APIs are consumed by the application code.
