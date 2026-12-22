# 08 — Security

## Authentication and authorisation

- **Authentication:** Google Sign-In → Firebase Authentication.
- Only authenticated users obtain a Firebase UID used as the Firestore document path root (`users/{uid}/...`).
- There is no in-app role or multi-tenant authorisation model beyond “data under the signed-in user’s UID”.

## Access-control rules

Firestore security rules are **not** defined in this repository. They must be configured in the Firebase Console. Recommended pattern (owner responsibility):

- Allow read/write only when `request.auth != null` and `request.auth.uid == userId` for paths under `users/{userId}`.

Without proper rules, data may be world-readable/writable depending on project mode.

## Data protection and sensitive data handling

- Health-related personal data (periods, symptoms, moods, notes) is stored locally in SQLite and in the user’s Firestore subtree.
- No encryption-at-rest layer beyond what the OS and Firebase provide is implemented in application code.
- Android backup is enabled (`allowBackup="true"`); review `backup_rules.xml` / `data_extraction_rules.xml` for production hardening.

## Secret / configuration management

- `google-services.json` contains project identifiers; treat as sensitive for production apps.
- Google Web Client ID appears in client code (`LoginScreen.kt`); this is normal for Google Sign-In but should not be confused with server secrets.
- No API keys for custom backends are present.

**Documentation and commits must never include private keys, service-account JSON, or production passwords.**

## Network security

- Firebase/Google SDKs use TLS.
- No custom certificate pinning or network-security-config beyond platform defaults was verified.

## Input validation

- Date ordering validated for periods (end ≥ start).
- Entity IDs are UUIDs generated client-side.
- Free-text fields (notes, custom symptom names) are stored as provided; no server-side sanitisation layer exists in this client.

## Known security limitations

| Item | Notes |
|---|---|
| Firestore rules not in repo | Must be set in Firebase Console |
| Destructive local migration | Data loss risk on schema change |
| Client-side only authz | Relies entirely on Firebase rules + UID path |
| Backup of health data | Default Android backup may include app data |
| No biometric / app lock | Not implemented |
