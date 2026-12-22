# 10 — Deployment

## Deployment targets and environments

| Target | Status |
|---|---|
| Local debug builds | Implemented (standard Android Studio / Gradle) |
| Release APK/AAB | Possible via Gradle; signing **Not configured** in-repo |
| Google Play Store | Not configured in this repository |
| CI/CD pipeline | Not configured / Not verified |

## Build / release process

Debug:

```bash
./gradlew :app:assembleDebug
```

Release (unsigned unless a signing config is added):

```bash
./gradlew :app:assembleRelease
# or
./gradlew :app:bundleRelease
```

`app/build.gradle.kts` sets `isMinifyEnabled = false` for the release build type and references default ProGuard files.

## Required configuration for distribution

- Production Firebase project with locked-down Firestore rules.
- Release keystore and `signingConfigs` (not present in repository).
- Correct `applicationId` / package if changed from the development id `com.example.trackflow`.
- Privacy policy and Play Console declarations for health-related data (owner responsibility).

## Packaging and signing

**Status: Not configured** in the checked-in Gradle files. No `signingConfig` blocks or keystore references were found.

## Deployment steps (high level)

1. Configure release signing.
2. Point the app at a production Firebase project (`google-services.json`).
3. Build AAB/APK.
4. Upload to Play Console (or distribute sideload APK).
5. Verify Google Sign-In with release SHA-1.

## Rollback / recovery

Not defined. For Play releases, use Play Console staged rollout / halt. Local data recovery depends on Firestore backup of the user document tree and/or Android backup.

## Current deployment status

Development / personal builds only. No evidence of a published production release pipeline in the repository.
