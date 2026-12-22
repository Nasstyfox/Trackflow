# 04 — Database

## Database technology and configuration

| Aspect | Detail |
|---|---|
| Local engine | Room (SQLite) |
| Database name | `period_database` |
| Version | 3 |
| Schema export | `exportSchema = false` |
| Migration strategy | `fallbackToDestructiveMigration()` |
| Type converters | `Converters` (for `LocalDate`) |

Source: `PeriodDatabase.kt`.

## Cloud database

Firebase Firestore (NoSQL). Data is stored under:

```
users/{firebaseUid}/
  periods/{id}
  symptoms/{id}
  moods/{id}
  notes/{id}
```

Documents mirror the Room entity fields (dates stored as ISO strings).

## Entities / tables

### periods

| Field | Type | Notes |
|---|---|---|
| id | String (PK) | UUID |
| startDate | LocalDate | required |
| endDate | LocalDate? | null while period is open |
| cycleLength | Int? | days since previous period start; computed |
| periodDuration | Int? | days inclusive; computed from start/end |

### symptoms

| Field | Type | Notes |
|---|---|---|
| id | String (PK) | UUID |
| date | LocalDate | |
| name | String | |
| intensity | String? | |
| custom | Boolean | default false |

### moods

| Field | Type | Notes |
|---|---|---|
| id | String (PK) | UUID |
| date | LocalDate | |
| mood | String | |

### notes

| Field | Type | Notes |
|---|---|---|
| id | String (PK) | UUID |
| date | LocalDate | |
| text | String | |

## Relationships

No foreign-key relationships are declared between tables. Logical association is by date (and by user via Firestore path / local device ownership).

## Data ownership and persistence responsibilities

- Room is the UI source of truth.
- Repository owns write-through to Firestore and listener-driven pull.
- On `startSyncing`, local records are uploaded first; then SnapshotListeners are attached.

## Local versus remote storage

| Concern | Local (Room) | Remote (Firestore) |
|---|---|---|
| Offline reads/writes | Yes | Queued when offline |
| Multi-device | N/A | Yes (after sync) |
| Schema migrations | Destructive fallback | Document shape evolution by client |

## Migrations and schema versioning

Current version = 3. No explicit Migration classes; destructive migration is used. This will wipe local data on schema change.

## Backup, synchronisation and deletion behaviour

- Android backup rules exist (`backup_rules.xml`, `data_extraction_rules.xml`) but content is the default template.
- Soft-delete is not implemented; entities are removed from both Room and Firestore on delete.
- No tombstone or conflict-resolution layer beyond “upload local first, then listen”.

## Relevant source files

- Entities: `PeriodEntry.kt`, `SymptomEntry.kt`, `MoodEntry.kt`, `NoteEntry.kt`
- DAOs: `PeriodDao.kt`, `SymptomDao.kt`, `MoodDao.kt`, `NoteDao.kt`
- Database: `PeriodDatabase.kt`
- Converters: `Converters.kt`
- Sync logic: `PeriodRepository.kt`
