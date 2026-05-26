# Provenance System

## Purpose
Complete journal of all data mutations for audit, debugging, and crash recovery. Every entity mutation appends a ProvenanceEvent; the journal supports query-by-entity, periodic pruning, and database recovery via rolling backups.

## ADDED Requirements

### Requirement: ProvenanceEvents Journal
The system SHALL append a ProvenanceEvent (id, entityType, entityId, eventType, timestamp, metadata JSON) on every data mutation (insert, update, delete) from every DAO. Metadata SHALL contain a JSON snapshot of changed field names with before/after values.

#### Scenario: Mutation creates provenance event
- **WHEN** a move is updated with a new name
- **THEN** a ProvenanceEvent is appended with entityType="move", entityId=<moveId>, eventType="UPDATED", and metadata containing {"name": {"before": "Old Name", "after": "New Name"}}

### Requirement: Query by Entity
The system SHALL return the ordered timeline of all events for a specific entity via `getEventsForEntity(entityType, entityId)`.

#### Scenario: Viewing entity history
- **WHEN** user inspects a move with 10 provenance events
- **THEN** the EventExplorer shows 10 events in reverse chronological order with event types and timestamps

### Requirement: Query by Type
The system SHALL filter events by type via `getEventsByType(eventType, sinceTimestamp)`, returning e.g., all DELETE events since a specific date.

#### Scenario: Finding recent deletions
- **WHEN** user queries for all DELETED events since 7 days ago
- **THEN** all provenance events with eventType="DELETED" and timestamp greater than 7 days ago are returned

### Requirement: Prune Old Events
The system SHALL prune events older than a configurable retention period (default 90 days) via `pruneEvents(beforeTimestamp)`.

#### Scenario: Auto-pruning
- **WHEN** the retention period is 90 days and events exist from 100 days ago
- **THEN** those events are deleted during the periodic prune sweep

### Requirement: Crash Recovery
The system SHALL scan for incomplete mutations on app launch after an unclean shutdown by detecting orphaned BEGIN events without COMMIT. Incomplete mutations SHALL be rolled back by applying inverse operations from metadata.

#### Scenario: Recovery from crash mid-transaction
- **WHEN** the app crashed during a move update (BEGIN event exists but no COMMIT)
- **THEN** ProvenanceService rollback applies the inverse change from the BEGIN event's metadata

### Requirement: Database Backup
The system SHALL create rolling SQLite backups every 6 hours, storing up to 5 backups in `.breakdex-master/backups/` with filename format `breakdex-backup-{YYYY-MM-DD-HH-MM}.db`. On DB corruption detection (PRAGMA integrity_check), the system SHALL auto-restore from the most recent clean backup.

#### Scenario: Corruption detected and restored
- **WHEN** PRAGMA integrity_check fails on app launch
- **THEN** the most recent non-corrupted backup is found by checking each backup, the main DB is overwritten with the clean backup, and a recovery event is logged

#### Scenario: Backup rotation
- **WHEN** 5 backups already exist and a new backup is created
- **THEN** the oldest backup is deleted to stay within the 5-backup limit

## State
```kotlin
data class ProvenanceEvent(
    val id: String,
    val entityType: String,      // "move", "combo", "fsrs_card", "review", "deck", "lab", etc.
    val entityId: String,
    val eventType: String,       // "CREATED", "UPDATED", "DELETED", "ARCHIVED", "RESTORED", "BEGIN", "COMMIT", "SYNCED"
    val timestamp: Long,         // epoch ms
    val metadata: String?        // JSON: changed field names + values before/after
)

data class BackupInfo(
    val path: String,
    val createdAt: Long,
    val fileSizeBytes: Long,
    val isCorrupted: Boolean?    // null = not checked yet
)
```

## UI
```
SettingsProvenanceSection
├── EventCount (total events stored)
├── PruneNowButton (manual prune, shows count of events to be removed)
├── RetentionPeriodSetting (90 days default, options: 30/60/90/180/365)
├── BackupStatus
│   ├── LastBackup (relative timestamp)
│   ├── BackupsCount ("X of 5 backups used")
│   └── BackupNowButton
└── IntegrityCheckButton → result dialog ("OK" or "Corruption detected, restoring...")

DevTools (debug builds only)
├── EventExplorer (list of all events, filterable)
├── EventDetail (expand event to show metadata JSON)
└── ForceCorruptionRecovery (test button to trigger restore)
```

## Data Flow
1. Each DAO wraps mutations: ProvenanceService.append(event) called after every insert/update/delete
2. Event stores entityType, entityId, eventType, and metadata JSON (serialized map of changed field names with before/after values)
3. Periodic backup: AlarmManager (Android) / BGTaskScheduler (iOS) triggers backup every 6h; copies DB file to `.breakdex-master/backups/`; manages max 5 backups (deletes oldest on rotation)
4. On app launch: ProvenanceService.checkIntegrity() runs PRAGMA integrity_check
5. If corruption detected: find most recent non-corrupted backup by checking each backup with integrity_check; overwrite main DB with clean backup; log recovery event in provenance
6. Crash recovery scan: ProvenanceService.scanForIncomplete() queries events since last clean launch timestamp for orphaned BEGIN events without COMMIT → rolls back by applying inverse operations from metadata
7. Prune: ProvenanceService.prune(before = now - retentionPeriod) deletes events older than threshold
