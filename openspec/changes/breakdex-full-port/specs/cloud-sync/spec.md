# Cloud Sync

## Purpose
Multi-provider cloud sync engine that synchronizes metadata and video assets between devices. Uses an operation queue pattern for durability, SHA-256 integrity verification, and supports Supabase, Google Drive, iCloud, and S3 providers.

## ADDED Requirements

### Requirement: Multi-Provider Architecture
The system SHALL implement a SyncProvider interface with implementations for Supabase, Google Drive, iCloud, and S3 providers. Each provider config SHALL be stored in the `sync_providers` table.

#### Scenario: Adding a sync provider
- **WHEN** user enables Supabase sync from the provider list
- **THEN** a SyncProvider row is created with provider_type=SUPABASE, enabled=true, and the provider appears in the sync settings with its status indicator

### Requirement: Operation Queue
The system SHALL persist every data mutation as a SyncOperation (CREATE/UPDATE/DELETE/UPLOAD/DOWNLOAD) in the `sync_operations` table with status (PENDING/IN_PROGRESS/COMPLETED/FAILED), priority, and retry count.

#### Scenario: Mutation creates sync operation
- **WHEN** user creates a new move and sync is enabled
- **THEN** a SyncOperation with type=CREATE, status=PENDING is inserted into sync_operations

### Requirement: Full Sync Cycle
The system SHALL execute a full sync cycle in order: auth → push metadata → upload videos → pull metadata → download videos. SyncProgress SHALL be emitted as StateFlow during each phase.

#### Scenario: Triggering manual sync
- **WHEN** user taps SyncNow and all providers are authenticated
- **THEN** the sync cycle pushes pending metadata, uploads queued videos, pulls remote changes, and downloads missing videos with progress visible on SyncProgressBar

### Requirement: Conflict Resolution
The system SHALL resolve conflicts using last-write-wins on updatedAt timestamp. The record with the most recent updatedAt wins regardless of origin.

#### Scenario: Conflict on simultaneous edit
- **WHEN** a move was edited on device A at T1 and on device B at T2 (T2 > T1), and device A pulls metadata
- **THEN** device B's version wins because its updatedAt is more recent

### Requirement: Integrity Verification
The system SHALL compute SHA-256 hash on upload and verify the hash against AssetManifest on download. Failed verification SHALL trigger re-download.

#### Scenario: Hash mismatch on download
- **WHEN** a video is downloaded and its computed SHA-256 does not match the AssetManifest.contentHash
- **THEN** the download is retried, and if still mismatched, a warning is shown in the UI

### Requirement: Network Policy
The system SHALL support three network policies: WiFi-only (default), metered network allowed, and offline mode (sync paused, queue accumulates).

#### Scenario: Switching to offline mode
- **WHEN** user sets network policy to Offline
- **THEN** sync operations accumulate in the queue without being processed until the policy is changed back

### Requirement: Space Management
The system SHALL enforce a configurable local cache limit (default 2GB). Oldest assets SHALL be evicted first when the limit is exceeded. Evicted assets SHALL be re-downloadable on demand.

#### Scenario: Cache limit exceeded
- **WHEN** cache usage reaches 2GB and a new video is downloaded
- **THEN** the oldest accessed asset is evicted, its local path cleared from AssetManifest, and a DOWNLOAD operation is queued for future retrieval

### Requirement: Tombstone Cleaning
The system SHALL prune completed sync operations after a 7-day TTL. Soft-deleted entities SHALL be synced as tombstones on remote.

#### Scenario: Pruning old operations
- **WHEN** a COMPLETED sync operation is older than 7 days
- **THEN** it is removed from sync_operations during the tombstone cleaner sweep

### Requirement: Safety Guard
The system SHALL enforce rate limiting (max 10 concurrent uploads) and per-provider quota checking.

#### Scenario: Rate limit reached
- **WHEN** 10 uploads are already in progress
- **THEN** additional UPLOAD operations remain in PENDING status until an active upload completes

## State
```kotlin
enum class SyncOperationType { CREATE, UPDATE, DELETE, UPLOAD, DOWNLOAD }
enum class SyncOperationStatus { PENDING, IN_PROGRESS, COMPLETED, FAILED }

data class SyncProvider(
    val id: String,
    val providerType: ProviderType, // SUPABASE, GDRIVE, ICLOUD, S3
    val displayName: String,
    val enabled: Boolean,
    val configJson: String,
    val createdAt: Long
)

data class SyncOperation(
    val id: String,
    val contentHash: String?,
    val operationType: SyncOperationType,
    val status: SyncOperationStatus,
    val priority: Int,
    val retryCount: Int,
    val createdAt: Long
)

data class SyncProgress(
    val phase: SyncPhase, // AUTH, PUSH_METADATA, UPLOAD_VIDEOS, PULL_METADATA, DOWNLOAD_VIDEOS
    val progress: Float,  // 0f..1f
    val currentOperation: String?,
    val totalOperations: Int,
    val completedOperations: Int,
    val failedOperations: Int
)

enum class NetworkPolicy { WIFI_ONLY, METERED, OFFLINE }

interface SyncProvider {
    suspend fun authenticate(): Result<Unit>
    suspend fun pushMetadata(entities: List<SyncableEntity>): Result<Unit>
    suspend fun pullMetadata(since: Long): Result<List<SyncableEntity>>
    suspend fun uploadVideo(hash: String, filePath: String, progress: (Float) -> Unit): Result<String>
    suspend fun downloadVideo(hash: String, remotePath: String, localPath: String, progress: (Float) -> Unit): Result<Unit>
}
```

## UI
```
SyncSettingsSection
├── SyncToggle (master enable/disable)
├── ProviderList
│   └── ProviderRow (icon, name, enabled toggle, status indicator)
├── NetworkPolicySelector (WiFi-only / Metered / Offline)
├── SyncNowButton → triggers full cycle
├── SyncProgressBar (phase + progress + operation count)
├── SpaceUsageCard (used / total, clear cache button)
└── LastSyncTimestamp

SyncOnboardingCard (shown on first sync enable)
├── ProviderSelection
├── AuthPrompt
└── FirstSyncButton
```

## Data Flow
1. User enables sync → ConnectivityService checks network state
2. SyncNow triggers full cycle: AuthService.authenticate() for each enabled provider
3. Push phase: SyncOperationsDao queries PENDING operations → SyncProvider.pushMetadata()
4. Upload phase: pending UPLOAD operations → hash file via AssetHashService → upload via SyncProvider.uploadVideo() with progress callback
5. Pull phase: SyncProvider.pullMetadata(since = lastSyncTimestamp) → merge with last-write-wins → persist via respective DAOs
6. Download phase: compare remote manifest with local AssetManifest → download missing/corrupt videos
7. Integrity check: verify SHA-256 on each downloaded file; delete and retry on mismatch
8. Tombstone cleaner: sweep operations older than 7d; sync soft-deleted entities as tombstones
9. SyncProgress emitted as StateFlow, observed by SyncProgressBar UI
