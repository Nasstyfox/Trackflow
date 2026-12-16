# TrackFlow 🩸📱

TrackFlow is a modern, offline-first period and health tracking Android application built with Jetpack Compose. It features local data persistence with Room, real-time cloud synchronization with Firebase, and predictive analytics for cycle tracking.

## ✨ Features

- **Offline-First Architecture**: All data is stored locally using Room, ensuring fast access and full functionality without internet.
- **Real-time Cloud Sync**: Seamlessly syncs local data to Firebase Firestore. If the app is uninstalled or the device is lost, your data is safely restored upon logging back in.
- **Google Authentication**: Secure and frictionless login using Google Sign-In.
- **Cycle Predictions**: Smart algorithms predict upcoming periods based on historical cycle lengths and durations.
- **Detailed Logging**: Track periods, symptoms (with intensity), daily moods, and custom notes.
- **Calendar & Statistics**: Visualize your cycle on a calendar and view comprehensive stats (average cycle, shortest/longest cycle, etc.).

## 🛠 Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Local Database**: Room DB (SQLite)
- **Cloud Database**: Firebase Firestore (NoSQL)
- **Authentication**: Firebase Auth (Google Sign-In)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Asynchronous Programming**: Kotlin Coroutines & Flow

## 🏗 Architecture

TrackFlow uses a hybrid **Room + Firestore** data synchronization model:
1. The UI observes Room DB (Single Source of Truth) via `StateFlow`.
2. User actions are written to Room instantly (ensuring zero-latency UI updates and offline support).
3. The `PeriodRepository` pushes those changes to Firestore asynchronously.
4. A Firestore `SnapshotListener` in the Repository listens for remote changes (e.g., from another device) and updates Room DB, which automatically updates the UI.

## 🚀 Setup & Installation

1. Clone the repository:
   `git clone https://github.com/Nasstyfox/Trackflow.git`
2. Open the project in Android Studio.
3. **Firebase Setup**: You must provide your own `google-services.json` file.
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app with the package name `com.example.trackflow`.
   - Enable **Google Authentication** in Firebase Auth.
   - Enable **Firestore Database**.
   - Download `google-services.json` and place it in the `app/` directory.
4. **Google Sign-In Setup**: 
   - Generate your SHA-1 fingerprint and add it to Firebase Project Settings.
   - Paste your Web Client ID into `LoginScreen.kt`.
5. Sync Gradle and Run the app!

## 🔮 Future Improvements
- [ ] Implement WorkManager for robust background syncing and retry logic on network failure.
- [ ] Add conflict resolution strategies for overlapping offline edits.
- [ ] Export data to PDF/CSV.
- [ ] Add dark mode support and dynamic colors.