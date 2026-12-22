# 06 — Setup and Installation

## Prerequisites

- Android Studio (recent stable recommended; project uses AGP 8.7.3).
- JDK 11+ compatible with the Android Studio installation.
- A Google account for Firebase Console.
- Git.

## Required runtimes, SDKs and tools

- Android SDK with compileSdk / targetSdk 35 support.
- Device or emulator running API 26+.

## Repository setup

```bash
git clone https://github.com/Nasstyfox/Trackflow.git
cd Trackflow
```

Open the project root in Android Studio and let Gradle sync.

## Dependency installation

Gradle resolves dependencies from Google Maven and Maven Central (see `settings.gradle.kts`). No manual dependency download is required beyond a successful Gradle sync.

## Environment / Firebase configuration

1. Create a Firebase project at https://console.firebase.google.com/.
2. Add an Android app with package name **`com.example.trackflow`**.
3. Enable **Google** sign-in provider under Authentication.
4. Create a **Firestore Database** (production or test mode according to your security needs).
5. Download `google-services.json` and place it at:

   ```
   app/google-services.json
   ```

6. Add your debug (and release) SHA-1 fingerprints to the Firebase Android app settings so Google Sign-In works.
7. In `LoginScreen.kt`, set the Google Web Client ID (OAuth 2.0 client of type Web) required by the Google Sign-In request.

**Never commit real production secrets.** The repository may contain a placeholder or developer-specific `google-services.json`; treat it as non-portable.

## Database setup

Room creates the local SQLite database on first run (`period_database`). No manual migration step is required. Schema version is 3 with destructive fallback.

Firestore collections are created automatically when the first documents are written under `users/{uid}/...`.

## How to build and run

1. Select a device/emulator (API 26+).
2. Run the `app` configuration from Android Studio, or:

   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:installDebug
   ```

3. Launch the app; complete Google Sign-In to enable cloud sync.

## Common setup problems

| Symptom | Likely cause | Resolution |
|---|---|---|
| Google Sign-In fails | Missing/incorrect SHA-1 or Web Client ID | Add SHA-1 in Firebase; set correct Web Client ID in `LoginScreen.kt` |
| Firestore permission errors | Security rules too restrictive | Adjust rules for authenticated user paths |
| Build fails on google-services | Missing `google-services.json` or wrong package | Place correct file under `app/` matching `com.example.trackflow` |
| Room data lost after update | Destructive migration | Expected with current configuration; avoid schema changes on production data without a proper Migration |

## Safe configuration examples

Use placeholders only in documentation:

```text
// LoginScreen.kt (illustrative)
val webClientId = "YOUR_WEB_CLIENT_ID.apps.googleusercontent.com"
```

Do not paste real client IDs, API keys or service-account credentials into documentation or source control.
