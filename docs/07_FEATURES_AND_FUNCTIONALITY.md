# 07 — Features and Functionality

Status vocabulary follows the project standard (Implemented / In Progress / Planned / Not implemented / N/A / Not verified / Not configured).

## Feature summary

| Feature | Status | Evidence / source | Notes |
|---|---|---|---|
| Google Sign-In | Implemented | `LoginScreen.kt`, `FirebaseAuthManager.kt`, `PeriodViewModel` | Requires Firebase + SHA-1 + Web Client ID |
| Offline period logging | Implemented | Room entities/DAOs, `PeriodRepository.insertPeriod` | Immediate local write |
| Period edit / delete | Implemented | Repository + History / dialog UI | Delete confirms in UI (recent polish) |
| Cycle length recalculation | Implemented | `recalculateCycleLengths` | Runs after insert/update/delete |
| Symptom logging (with intensity) | Implemented | `SymptomEntry`, Daily Log | Custom flag supported |
| Mood logging | Implemented | `MoodEntry`, Daily Log | |
| Notes | Implemented | `NoteEntry`, Daily Log | |
| Calendar view | Implemented | `CalendarScreen.kt` | Shows periods, indicators for symptoms/moods/notes, today highlight |
| Daily log per date | Implemented | `DailyLogScreen.kt` | |
| History list | Implemented | `HistoryScreen.kt` | Edit entry point |
| Statistics | Implemented | `StatisticsScreen.kt`, `getStats` | Averages, shortest/longest, totals |
| Cycle prediction | Implemented | `getPrediction`, Home screen | Confidence: low/medium/high |
| Cloud sync (Firestore) | Implemented | `startSyncing` / listeners | Local-first upload then listeners |
| Multi-device conflict resolution | Not implemented | README future list | |
| WorkManager background sync | Planned | README future list | |
| Export PDF/CSV | Planned | README future list | |
| Full dark mode / dynamic colour | Planned / In Progress | Theme files + recent polish commits | Partial theme work exists |

## User workflows

### First launch / sign-in
1. App opens → Login screen if no Firebase user.
2. Google Sign-In → token → Firebase credential.
3. On success, sync starts; main navigation appears.

### Log a period
1. Home (or History) → add/edit dialog.
2. Choose start (and optional end) date.
3. Saved to Room; duration and neighbouring cycle lengths recalculated; uploaded to Firestore.

### Log symptoms / mood / note
1. Calendar → select day → Daily Log.
2. Add or edit entries for that date.
3. Written locally and to Firestore.

### View predictions and stats
- Home shows prediction message and countdown.
- Statistics screen shows aggregate metrics derived from stored periods.

## Validation and error handling

- End date before start date is blocked (recent fix).
- Delete of a period requires confirmation.
- Network failures on Firestore writes are logged; local data remains.

## Known limitations

- Destructive Room migrations can erase local data on schema change.
- Sync model assumes primarily single-device usage; concurrent offline edits across devices can overwrite.
- Example unit/instrumented tests only; no domain test suite verified.
- Prediction confidence is heuristic (sample size + std. dev.), not a medical claim.
