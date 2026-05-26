# Settings Extras

## Purpose
Extended settings screen with category management, label customization, data export/import, recently deleted recovery, and storage management.

## ADDED Requirements

### Requirement: Category Management
The system SHALL support adding, renaming, and deleting move categories. Each category SHALL have an optional color from 12 presets. Deleting a category SHALL show the count of moves using it and either reassign or confirm deletion.

#### Scenario: Adding a category
- **WHEN** user types "Powermoves" in the add category field and picks the red color preset
- **THEN** the category is added to the categories list with the red swatch

#### Scenario: Deleting a used category
- **WHEN** user attempts to delete a category used by 5 moves
- **THEN** a dialog shows "5 moves use this category. Delete anyway?" with Cancel and Delete options

### Requirement: Category Usage Tracking
The system SHALL display the count of moves assigned to each category. Categories with 0 moves SHALL be hidden from the category picker (optional).

#### Scenario: Viewing category counts
- **WHEN** the category management screen is opened
- **THEN** each CategoryRow displays its move count badge (e.g., "Powermoves: 12 moves")

### Requirement: Label Customization
The system SHALL support adding, renaming, and deleting free-form labels. Labels SHALL be shown as chips in move detail.

#### Scenario: Adding a label
- **WHEN** user adds label "favorite" via inline text field
- **THEN** the label appears in the label list and is available as a chip for all moves

### Requirement: Data Export
The system SHALL support two export formats: text summary (formatted report of all stats, moves, combos, labs, sync status) and JSON backup (full database export as a single .json file). The export SHALL open the platform share sheet.

#### Scenario: Exporting JSON backup
- **WHEN** user taps Export and selects JSON format
- **THEN** all database tables are serialized into a single .json file and the share sheet opens

### Requirement: Data Import
The system SHALL support importing a JSON backup file with a preview screen showing table-by-table record counts. Two modes SHALL be available: MERGE (add records, skip duplicates by ID) and REPLACE (clear existing data, import from file).

#### Scenario: Importing with MERGE mode
- **WHEN** user selects a JSON backup and chooses MERGE mode
- **THEN** records are inserted only where IDs do not already exist, and the preview shows the count of new records to be added

#### Scenario: Importing with REPLACE mode
- **WHEN** user selects a JSON backup and chooses REPLACE mode
- **THEN** all existing data is cleared, and all records from the backup file are inserted in a single transaction

### Requirement: Recently Deleted
The system SHALL list all moves where `archived = true` with a deleted-at timestamp. Each entry SHALL have Restore (un-archive) and Permanently Delete options. Moves SHALL be auto-purged after 30 days.

#### Scenario: Restoring an archived move
- **WHEN** user taps Restore on an archived move
- **THEN** the move's archived flag is set to false and it reappears in the Arsenal list

#### Scenario: Auto-purge after 30 days
- **WHEN** a move has been archived for 31 days
- **THEN** the auto-purge cron removes it permanently from the database

### Requirement: Storage Info
The system SHALL display device free storage (GB/TB) and the breakdex folder size calculated recursively. A "Clear All Data" button SHALL use a 3-step confirmation flow before auto-creating a JSON backup and truncating all tables.

#### Scenario: Clearing all data
- **WHEN** user completes the 3-step confirmation (Are you sure? → Cannot be undone → type "DELETE")
- **THEN** a JSON backup is created, all tables are truncated, SettingsService defaults are reset, and the app navigates to empty state

## State
```kotlin
data class Category(
    val name: String,
    val colorHex: String,
    val moveCount: Int
)

data class Label(
    val id: String,
    val name: String
)

data class RecentlyDeletedMove(
    val move: Move,
    val deletedAt: Long
)

data class StorageInfo(
    val deviceFreeBytes: Long,
    val appUsedBytes: Long,
    val breakdexFolderBytes: Long
)

data class ExportBundle(
    val textSummary: String,
    val jsonBackup: String     // serialized JSON
)

enum class ImportMode { MERGE, REPLACE }
```

## UI
```
SettingsExtrasScreen
├── CategoryManagementSection
│   ├── AddCategoryButton → inline text field + color picker
│   ├── CategoryList
│   │   └── CategoryRow (color swatch, name, move count badge, edit icon, delete icon)
│   └── ColorPickerRow (12 preset circles, selectable)
├── LabelManagementSection
│   ├── AddLabelButton → inline text field
│   └── LabelList
│       └── LabelChip (name + delete X)
├── DataSection
│   ├── ExportButton → ExportPreviewSheet (summary text + JSON file)
│   ├── ImportButton → file picker → ImportPreviewSheet (changes preview)
│   └── ImportModeSelector (Merge / Replace)
├── RecentlyDeletedSection
│   ├── DeletedMoveRow (name, deleted-at, Restore button, PermanentDelete button)
│   └── AutoPurgeInfo ("Auto-deleted after 30 days")
├── StorageSection
│   ├── FreeSpaceRow (device free: X.XX GB)
│   ├── AppSizeRow (breakdex folder: X.XX MB)
│   └── ClearAllDataButton → triple-confirm flow
└── AboutSection
    ├── VersionNumber
    └── LicensesLink
```

## Data Flow
1. Category add/rename/delete → SettingsService updates categories list in multiplatform-settings; move counts recomputed via MovesDao
2. Label add/rename/delete → SettingsService persists labels list; labels referenced by moves stored in `moves.labels` field (comma-separated or JSON array)
3. Export → ExportService generates text summary by aggregating all DAO stats → generates JSON backup by serializing all tables → saves to temp file → opens share sheet
4. Import → file picker returns JSON file path → ExportService.parseJsonBackup() → preview screen shows table-by-table record counts → user confirms → ImportService processes in a transaction (MERGE: INSERT OR IGNORE; REPLACE: DELETE ALL + INSERT ALL)
5. Recently deleted → MovesDao.getArchived() returns archived moves; Restore sets archived=false; PermanentDelete calls MovesDao.hardDelete(); auto-purge cron runs on app foreground
6. Free space: platform expect/actual StorageInfoProvider returns device free space and app folder size
7. Clear all: backup first, then on confirm, truncate all tables, reset SettingsService defaults, navigate to empty state
