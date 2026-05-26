# Data Persistence Delta

## Purpose
Expands the SQLDelight schema from 10 to 24 tables and introduces per-entity DAO interfaces for better query organization and testability.

## MODIFIED Requirements

### Requirement: Schema Expansion (+14 new tables)
The system SHALL expand the database schema from 10 tables to 24 tables by adding 14 new tables and modifying 2 existing tables. The migration SHALL be additive only through SQLDelight .sqm migration files.

#### Scenario: Database version 24 migration
- **WHEN** app launches after update from schema v10 to v24
- **THEN** all 14 new tables are created, `moves` gains `archived`, `content_hash`, and `image_paths` columns, and `sets` gains `move_ids` column without data loss

#### Scenario: New tables created
- **WHEN** the migration completes
- **THEN** battle_results, sync_log, labs, milestones, lab_moves, lab_entries, achievements, aura_links, aura_presets, asset_manifest, asset_copies, sync_providers, sync_operations, and provenance_events tables all exist

### Requirement: Modified Moves Table
The system SHALL add `archived` INTEGER DEFAULT 0, `content_hash` TEXT, and `image_paths` TEXT (JSON array) columns to the `moves` table.

#### Scenario: Move with content hash and images
- **WHEN** a move has video imported and 2 images attached
- **THEN** moves.content_hash references the video in asset_manifest, and moves.image_paths stores ["path1.jpg","path2.jpg"] as a JSON array

### Requirement: Modified Sets Table
The system SHALL add a `move_ids` TEXT column (JSON array) to the `sets` table for quick lookup, nullable for backward compatibility.

#### Scenario: Set with quick lookup column
- **WHEN** a set has move IDs ["abc","def","ghi"]
- **THEN** sets.move_ids stores the JSON array, enabling fast move membership checks without joining set_items

### Requirement: DAO Pattern (Replaces Monolithic Repository)
The system SHALL replace the single `BreakdexRepository` class with per-entity DAO interfaces. Each DAO SHALL be a Kotlin interface with 5-15 query methods backed by SQLDelight .sq queries. A `BreakdexRepository` facade SHALL wire DAOs together for cross-cutting transactional operations.

#### Scenario: Transactional review processing
- **WHEN** `processReview()` is called
- **THEN** BreakdexRepository coordinates FsrsCardsDao, ReviewsDao, and ProvenanceEventsDao within a single SQLDelight transaction

#### Scenario: Single-entity query
- **WHEN** a component needs all combos
- **THEN** it calls CombosDao.getAll() directly without going through the repository facade

### Requirement: Index Creation
The system SHALL create indexes on: `provenance_events(entity_type, entity_id)`, `sync_operations(status, priority)`, `asset_copies(content_hash)`, and `reviews(card_id, reviewed_at)`.

#### Scenario: Efficient provenance query
- **WHEN** querying all provenance events for a specific move entity
- **THEN** the index on (entity_type, entity_id) is used, avoiding a full table scan

## ADDED Requirements

### Requirement: Battle Results Table
The system SHALL add a `battle_results` table with columns: id (TEXT PK), score (INTEGER), moves_reviewed (INTEGER), difficulty (TEXT), longest_streak (INTEGER), duration_ms (INTEGER), completed_at (INTEGER).

#### Scenario: Storing a battle result
- **WHEN** a battle session ends with score 45, 20 moves reviewed, STANDARD_45 difficulty, and 8 as longest streak
- **THEN** a battle_results row is inserted with those values

### Requirement: Sync Log Table
The system SHALL add a `sync_log` table with columns: id (TEXT PK), entity_id (TEXT), entity_table (TEXT), action (TEXT), synced (INTEGER as Boolean), video_synced (INTEGER as Boolean), created_at (INTEGER).

#### Scenario: Logging a sync action
- **WHEN** a move is pushed to the remote provider
- **THEN** a sync_log row records the entity_id, entity_table, action="PUSH", synced=true

## State (Delta Types)
```kotlin
data class BattleResultDto(
    val id: String, val score: Int, val movesReviewed: Int,
    val difficulty: String, val longestStreak: Int,
    val durationMs: Long, val completedAt: Long
)

data class LabDto(
    val id: String, val name: String, val labType: String,
    val status: String, val createdAt: Long, val updatedAt: Long
)

data class MilestoneDto(
    val id: String, val labId: String, val title: String,
    val completedAt: Long?
)

data class LabEntryDto(
    val id: String, val labId: String, val content: String,
    val videoPath: String?, val createdAt: Long
)

data class AuraLinkDto(
    val fromMoveId: String, val toMoveId: String,
    val affinity: String, val createdAt: Long
)

data class AuraPresetDto(
    val id: String, val name: String, val isDefault: Boolean,
    val links: String  // JSON
)

data class AchievementDto(
    val moveId: String, val tier: String, val achievedAt: Long
)

data class AssetManifestDto(
    val contentHash: String, val fileSizeBytes: Long,
    val localPath: String, val mimeType: String,
    val sourceType: String, val createdAt: Long
)

data class AssetCopyDto(
    val id: String, val contentHash: String, val provider: String,
    val remotePath: String, val status: String, val uploadedAt: Long?
)

data class SyncOperationDto(
    val id: String, val contentHash: String?, val operationType: String,
    val status: String, val priority: Int, val retryCount: Int,
    val createdAt: Long
)

data class ProvenanceEventDto(
    val id: String, val entityType: String, val entityId: String,
    val eventType: String, val timestamp: Long, val metadata: String?
)
```

## Data Flow
1. Each DAO interface extends `BreakdexDao<T>` with common CRUD operations; specific query methods added per entity
2. `BreakdexRepository` instantiated with all DAOs; cross-cutting methods coordinate multiple DAOs in a single SQLDelight transaction
3. Repository exposed via Koin singleton; individual DAOs accessible for single-entity operations
4. Migration from v10 to v24 handled by SQLDelight `.sqm` migration files; additive only, no destructive changes
5. Indexes added for: `provenance_events(entity_type, entity_id)`, `sync_operations(status, priority)`, `asset_copies(content_hash)`, `reviews(card_id, reviewed_at)`
