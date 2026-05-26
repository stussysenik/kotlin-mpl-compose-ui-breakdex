# Content-Addressable Storage

## Purpose
SHA-256 content-addressed video storage that eliminates duplicate files, provides integrity verification, and tracks per-provider asset copies across local and cloud locations.

## ADDED Requirements

### Requirement: SHA-256 Content Hashing
The system SHALL compute the SHA-256 hash of every imported video file via platform crypto (java.security.MessageDigest on Android, CommonCrypto on iOS) and use the hash as the canonical identifier for deduplication and integrity checks.

#### Scenario: Computing hash on import
- **WHEN** a video file is imported from gallery
- **THEN** its SHA-256 hash is computed and stored as content_hash in the AssetManifest table

### Requirement: Canonical Folder Structure
The system SHALL store video files at the path `{documents}/.breakdex-master/videos/{prefix}/{suffix}.mp4` where prefix is hash.substring(0,2) and suffix is hash.substring(2).

#### Scenario: Resolving a video path by hash
- **WHEN** the system needs the local path for hash "a1b2c3d4..."
- **THEN** it resolves to `.breakdex-master/videos/a1/b2c3d4....mp4`

### Requirement: AssetManifest and AssetCopies Tables
The system SHALL maintain AssetManifest (contentHash, fileSizeBytes, localPath, mimeType, sourceType, createdAt) and AssetCopies (id, contentHash, provider, remotePath, status, uploadedAt) tables for tracking all asset locations and sync state.

#### Scenario: Creating manifest on import
- **WHEN** a new video is imported that does not match an existing hash
- **THEN** an AssetManifest row is inserted and an AssetCopy with provider="local", status=SYNCED is created

### Requirement: Hash-Based Deduplication
The system SHALL check if content_hash already exists in AssetManifest before copying a file to storage. If the hash exists, the existing local path SHALL be reused and the source file deleted.

#### Scenario: Duplicate import
- **WHEN** a user imports a video that is already stored (identical SHA-256)
- **THEN** the existing file path is returned, the duplicate source is deleted, and no new storage is consumed

### Requirement: Two-Copy Minimum Policy
The system SHALL enforce that each asset exists in at least 2 locations (1 local + 1 cloud). The UI SHALL display a warning badge when this policy is violated.

#### Scenario: Asset with only local copy
- **WHEN** an asset has only a local AssetCopy and no synced cloud copy
- **THEN** the VideoSourceBadge shows "1 copy - backup needed"

### Requirement: Legacy Migration
The system SHALL scan all moves with old-style video paths on first launch after update, compute SHA-256 for each, move the file to the canonical location, and update both the AssetManifest and move records.

#### Scenario: Migration on first launch
- **WHEN** the app is updated from a version using UUID-based video paths
- **THEN** all legacy videos are hashed, moved to canonical paths, and their AssetManifest entries are created

### Requirement: Integrity Verification on Read
The system SHALL verify the file's SHA-256 against the stored AssetManifest.contentHash before serving any video path. On mismatch, a re-download from a cloud copy SHALL be triggered.

#### Scenario: Corrupted file detected
- **WHEN** a video file's computed SHA-256 does not match AssetManifest.contentHash
- **THEN** the file is marked as corrupt, a DOWNLOAD sync operation is queued, and the UI shows a warning icon

## State
```kotlin
data class AssetManifest(
    val contentHash: String,
    val fileSizeBytes: Long,
    val localPath: String,
    val mimeType: String,       // "video/mp4", "video/quicktime"
    val sourceType: SourceType, // CAMERA, GALLERY, DOWNLOAD, EXPORT
    val createdAt: Long
)

data class AssetCopy(
    val id: String,
    val contentHash: String,
    val provider: String,       // "local", "supabase", "gdrive", "icloud", "s3"
    val remotePath: String,
    val status: CopyStatus,     // PENDING, SYNCED, FAILED
    val uploadedAt: Long?
)

enum class SourceType { CAMERA, GALLERY, DOWNLOAD, EXPORT }
enum class CopyStatus { PENDING, SYNCED, FAILED }
```

## UI
```
VideoSourceBadge (shown on move detail video)
├── StorageIcon (local / cloud / both)
├── CopyCount ("2 copies" / "1 copy - backup needed")
└── IntegrityIcon (checkmark / warning on hash mismatch)

AssetInspector (debug/developer mode)
├── ContentHashDisplay (truncated hex with copy button)
├── FileSizeDisplay (human readable)
├── CopyList (per-provider: status, location, uploaded time)
└── VerifyButton → integrity check result

LegacyMigrationBanner (shown during migration)
├── Progress ("Migrating X videos...")
├── ProgressBar
└── CountLabel
```

## Data Flow
1. Video import (camera/gallery/files): VideoService.importVideo(sourcePath) → compute SHA-256 → check AssetManifestDao.exists(hash)
2. If exists: return existing localPath; delete source (deduplication)
3. If not exists: copy file to `{prefix}/{suffix}.mp4` in canonical folder; insert AssetManifest row; if sync enabled, create AssetCopy for local + queue SyncOperation for upload
4. On video read: CanonicalFolderService.resolvePath(hash) → verifyIntegrity(hash, localPath) → if hash matches, return path; if not, mark manifest corrupt, attempt re-download
5. Migration: scan all moves for non-hash video paths → for each, compute hash, move file to canonical path, update move.videoPath, insert AssetManifest
6. Integrity check: read file, compute SHA-256, compare with AssetManifest.contentHash
7. Two-copy check: on sync completion, verify each AssetManifest has ≥1 AssetCopy with status SYNCED (excluding local); show badge if not
