# Move Library Delta

## Purpose
Enhances the core move library with archive (soft-delete), multi-entry notes, content hash tracking, image paths, and managed album integration.

## MODIFIED Requirements

### Requirement: Archive Support (was: Hard delete only)
The system SHALL replace hard delete with soft-delete via an `archived` flag (INTEGER DEFAULT 0). Archived moves SHALL be moved to the RecentlyDeleted screen. Restore SHALL set archived=0. Permanent delete SHALL remove from the database entirely. Move queries in the Arsenal list SHALL filter `WHERE archived = 0` by default.

#### Scenario: Archiving a move
- **WHEN** user archives a move named "Windmill" with reason "replaced with better angle"
- **THEN** moves.archived is set to 1, moves.archived_at is set to now, and the move disappears from the Arsenal list

#### Scenario: Restoring an archived move
- **WHEN** user taps Restore on an archived move
- **THEN** archived is set to 0, and the move reappears in the Arsenal list

#### Scenario: Permanent delete
- **WHEN** user permanently deletes an archived move
- **THEN** the move and all associated data (combo_moves, fsrs_cards, reviews, achievements, notes) are hard-deleted

### Requirement: Multi-Entry Move Notes (was: Single notes field)
The system SHALL replace the single `notes` TEXT column with a `move_note_entries` table (id TEXT PK, move_id TEXT FK, body TEXT, created_at INTEGER). Notes SHALL be displayed as a timeline in MoveDetailScreen, with each entry independently deletable.

#### Scenario: Adding a note entry
- **WHEN** user adds a new note to a move
- **THEN** a new move_note_entries row is inserted with the current timestamp, and the note appears at the top of the notes timeline

#### Scenario: Deleting a single note entry
- **WHEN** user deletes one note entry from a move with 5 notes
- **THEN** only that entry is removed; the other 4 remain

### Requirement: Content Hash Tracking (was: No content hashing)
The system SHALL add a `content_hash` TEXT column to `moves` linking to `asset_manifest.content_hash`. Video display SHALL resolve via AssetManifest lookup rather than direct path.

#### Scenario: Resolving video path via content hash
- **WHEN** a move has content_hash="abc123..." and its video needs to be played
- **THEN** AssetManifestDao.getByHash("abc123...") returns the local path, and the video is played from that resolved path

### Requirement: Image Paths (was: No images)
The system SHALL add an `image_paths` TEXT column to `moves` storing a JSON array of image paths. Images SHALL be displayed as a horizontal scrollable strip in MoveDetailScreen. Images SHALL be imported from camera/gallery and stored in content-addressed storage for images.

#### Scenario: Adding images to a move
- **WHEN** user imports 2 images for a move via camera capture
- **THEN** images are saved to content-addressed storage, and moves.image_paths stores ["canonical/path1.jpg","canonical/path2.jpg"] as JSON

#### Scenario: Displaying image strip
- **WHEN** a move has 3 images stored
- **THEN** a horizontal scrollable strip of 3 thumbnails is shown in MoveDetailScreen, each tappable for full-screen viewing

## ADDED Requirements

### Requirement: Managed Album (was: No album integration)
The system SHALL create and manage a "Breakdex" photo album on iOS via `NativeVideoAlbum` expect/actual. Videos and images SHALL be saved to the album on import. The album SHALL be reconciled on sync.

#### Scenario: Video saved to album on import
- **WHEN** user imports a video from camera
- **THEN** the video is saved both to content-addressed storage and to the "Breakdex" Photos album

#### Scenario: Album reconciliation on sync
- **WHEN** videos are downloaded from cloud during sync
- **THEN** newly downloaded videos are added to the "Breakdex" album if missing

## State (Delta Types)
```kotlin
// New columns on moves
data class MoveArchiveInfo(
    val archived: Boolean,
    val archivedAt: Long?,
    val archiveReason: String?
)

data class MoveNoteEntry(
    val id: String,
    val moveId: String,
    val body: String,
    val createdAt: Long
)

data class MoveImages(
    val imagePaths: List<String>  // deserialized from JSON array
)
```

## Data Flow
1. Archive: MovesDao.archive(moveId, reason?) sets archived=1, archived_at=now → move hidden from Arsenal → appears in RecentlyDeleted
2. Restore: MovesDao.restore(moveId) sets archived=0 → move reappears in Arsenal
3. Permanent delete: MovesDao.hardDelete(moveId) removes move + all associated data (combo_moves, fsrs_cards, reviews, achievements, notes)
4. Notes: MoveNoteEntriesDao CRUD per move; notes displayed in reverse chronological order (newest first)
5. Content hash: on video import, VideoService sets moves.content_hash; video display resolves via AssetManifestDao.getByHash(contentHash)
6. Images: `image_paths` managed as JSON array; utility functions serialize/deserialize; image paths resolved via CanonicalFolderService
