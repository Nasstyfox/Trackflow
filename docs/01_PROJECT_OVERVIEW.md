# 01 — Project Overview

## Project purpose and background

**TrackFlow** is an offline-first Android period and health tracking application. It enables users to log menstrual periods, symptoms (with intensity), daily moods and free-text notes, view them on a calendar, review history, and receive cycle predictions and statistics.

The application prioritises local-first operation so that core functionality remains available without network connectivity, while providing optional real-time cloud synchronisation via Firebase for backup and multi-device recovery.

## Problem being addressed

Users need a reliable, private way to track menstrual cycles and related health data with predictive insights, without depending on constant internet access or losing data when switching devices.

## Objectives

- Provide fast, offline-capable period, symptom, mood and note logging.
- Offer cycle-length and period-duration predictions based on historical data.
- Surface calendar visualisation and aggregate statistics.
- Support secure Google Sign-In and optional cloud backup/sync.
- Keep the UI modern and responsive using Jetpack Compose.

## Intended users and usage context

Primary users are individuals who track menstrual health on Android devices (minSdk 26). The app is designed for personal use; multi-user collaboration is not a current goal.

## Project scope and exclusions

**In scope (implemented or partially implemented):**
- Local persistence of periods, symptoms, moods and notes (Room).
- Cloud sync of the same entities to Firebase Firestore under the authenticated user.
- Google authentication.
- Cycle predictions and basic statistics.
- Calendar, history, home and statistics screens plus daily log.

**Out of scope / Planned (from README future improvements):**
- WorkManager-based robust background sync and retry.
- Advanced conflict-resolution strategies for concurrent offline edits.
- Data export (PDF/CSV).
- Dark mode and dynamic colours (theme work is ongoing but full dark-mode support is listed as future).

## High-level requirements (derived from implementation)

- Offline-first data access with Room as single source of truth for the UI.
- Asynchronous push of local changes to Firestore and pull of remote changes via SnapshotListeners.
- Prediction confidence based on number and variance of observed cycle lengths.
- Navigation between Home, Calendar, History, Statistics and per-day Daily Log.

## Current project status

**Status:** Implemented core features; ongoing UI polish and bug-fix iterations (see recent commits on branch `v2` / `docs/project-documentation`).

The application builds and runs as an Android app. Formal test coverage beyond the generated example unit/instrumented tests is limited.

## Confirmed constraints and assumptions

- Package / applicationId: `com.example.trackflow`.
- Firebase project and `google-services.json` must be supplied by the developer; they are not committed in a usable form for arbitrary clones.
- Google Web Client ID must be configured in `LoginScreen.kt` for Sign-In.
- Destructive migration is used for Room schema changes (`fallbackToDestructiveMigration`).
- Single-user, primarily single-device model for sync (local data is uploaded before listeners attach).
