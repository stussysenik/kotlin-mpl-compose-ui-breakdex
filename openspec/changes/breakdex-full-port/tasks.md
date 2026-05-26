## 1. Schema Expansion (10 → 24 tables)

- [x] 1.1 Add battle_results table (id, score, movesReviewed, difficulty, longestStreak, duration, completedAt)
- [x] 1.2 Add sync_log table (id, entityId, entityTable, action, synced, videoSynced, createdAt)
- [x] 1.3 Add labs table (id, name, labType, status, createdAt, updatedAt)
- [x] 1.4 Add milestones table (id, labId, title, completedAt)
- [x] 1.5 Add lab_moves table (labId, moveId, sequenceIndex)
- [x] 1.6 Add lab_entries table (id, labId, content, videoPath, createdAt)
- [x] 1.7 Add achievements table (id, moveId, tier, achievedAt)
- [x] 1.8 Add aura_links table (fromMoveId, toMoveId, affinity, createdAt)
- [x] 1.9 Add aura_presets table (id, name, isDefault, links)
- [x] 1.10 Add asset_manifest table (contentHash, fileSizeBytes, localPath, mimeType, sourceType, createdAt)
- [x] 1.11 Add asset_copies table (id, contentHash, provider, remotePath, status, uploadedAt)
- [x] 1.12 Add sync_providers table (id, providerType, displayName, enabled, configJson, createdAt)
- [x] 1.13 Add sync_operations table (id, contentHash, operationType, status, priority, retryCount, createdAt)
- [x] 1.14 Add provenance_events table (id, entityType, entityId, eventType, timestamp, metadata)
- [x] 1.15 Add move_note_entries table (id, moveId, body, createdAt)
- [x] 1.16 Add existing schema migration for new tables
- [x] 1.17 Add triggers and indexes (unique names, composite indexes, performance indexes)

## 2. Domain Model Expansion

- [x] 2.1 Add domain models: BattleResult, BattleDifficulty, Lab, LabType, LabStatus, Milestone, LabEntry, Achievement, AchievementTier, AuraLink, AuraAffinity, AuraPreset, AssetManifest, AssetCopy, SyncProvider, SyncOperation, ProvenanceEvent, MoveNoteEntry
- [x] 2.2 Add sealed classes: BattleState, MoveDetailState, MoveDetailEvent, LoadingState
- [x] 2.3 Add view models: ReviewCardDisplaySettings, SyncProgress, ComboStats, ProvenanceReport
- [x] 2.4 Add AppMode sealed class (ANKI, PARTY) with providers

## 3. DAO Layer (Data Access Objects)

- [x] 3.1 Implement MovesDao (all existing + archive/restore/search queries)
- [x] 3.2 Implement CombosDao (CRUD + steps ordering)
- [x] 3.3 Implement ReviewsDao (CRUD + stats aggregation + history queries)
- [x] 3.4 Implement FsrsCardsDao (CRUD + due queries + state counts + batch operations)
- [x] 3.5 Implement DecksDao (CRUD + deck-move management)
- [x] 3.6 Implement LabsDao (CRUD + milestone + lab-move management)
- [x] 3.7 Implement AchievementsDao (CRUD + tier advancement)
- [x] 3.8 Implement AuraDao (aura links + presets CRUD)
- [x] 3.9 Implement SetsDao (sets CRUD + set items management)
- [x] 3.10 Implement AssetManifestDao (CRUD + hash lookup)
- [x] 3.11 Implement AssetCopiesDao (CRUD + per-provider queries)
- [x] 3.12 Implement SyncOperationsDao (queue management + retry)
- [x] 3.13 Implement SyncProvidersDao (provider config CRUD)
- [x] 3.14 Implement ProvenanceEventsDao (append + query + prune)
- [x] 3.15 Implement MoveNoteEntriesDao (CRUD per move)
- [x] 3.16 Implement BattleResultsDao (CRUD + stats queries)

## 4. Repository & Service Layer

- [x] 4.1 Implement SettingsService (all 20+ settings with StateFlow wrappers)
- [x] 4.2 Implement VideoService (import, validate, thumbnail, path resolution)
- [ ] 4.3 Implement VideoPathResolver (relative path resolution + healing)
- [ ] 4.4 Implement canonical storage services (CanonicalFolderService, CanonicalImportGate, CanonicalReconcileService)
- [x] 4.5 Implement provenance journal (append, query, prune, crash recovery)
- [ ] 4.6 Implement sync engine (SyncService with full cycle: auth → push → upload → pull → download)
- [ ] 4.7 Implement asset sync (AssetSyncEngine, AssetHashService, ManifestSerializer)
- [ ] 4.8 Implement auth service (Supabase email/password + anonymous)
- [x] 4.9 Implement deck service (deck CRUD + review session logic)
- [x] 4.10 Implement achievement service (tier advancement + garden state)
- [ ] 4.11 Implement media playback coordinator (global media arbiter)
- [ ] 4.12 Implement media cleanup service
- [ ] 4.13 Implement stats export service (text summary + JSON backup/restore)
- [ ] 4.14 Implement database recovery service (rolling backups + auto-restore)
- [ ] 4.15 Implement automation fixture service (test data seeding)
- [ ] 4.16 Implement managed album reconciliation service
- [ ] 4.17 Implement connectivity service
- [ ] 4.18 Implement cloud provider registry + providers (Supabase, GDrive, iCloud, S3)
- [ ] 4.19 Implement background sync manager + network policy
- [ ] 4.20 Implement thumbnail load coordinator

## 5. State Machines

- [x] 5.1 Implement generic Machine<S, E> sealed class with pure transition function
- [x] 5.2 Implement StateMachineController with reactive StateFlow
- [x] 5.3 Implement BattleMachine (idle/ready/active/scoring/results with timer + scoring)
- [x] 5.4 Implement MoveDetailMachine (full CRUD lifecycle with rename/delete/save states)
- [x] 5.5 Implement LoadingStateMachine (idle/loading/downloading/ready/timeout/error/retrying)

## 6. Screen Implementation

- [ ] 6.1 Implement BattleScreen (timer ring, streak counter, score, difficulty selection, results)
- [ ] 6.2 Implement PartyScreen (shake-to-discover, decelerating cycle, spring reveal, lockout)
- [ ] 6.3 Implement FlowScreen (canvas graph, focus mode, cluster inspection, aura presets)
- [ ] 6.4 Implement LabScreen (kanban board, project list, set builder, milestone list, achievement garden)
- [ ] 6.5 Implement LabDetailScreen (per-lab view with entries, milestones, moves)
- [ ] 6.6 Implement StatsScreen (heatmap calendar, due card summary, progress explorer, top moves)
- [ ] 6.7 Implement ComboListScreen (combo grid/list with search)
- [ ] 6.8 Implement ComboDetailScreen (step timeline, video, edit/delete)
- [ ] 6.9 Implement AuthScreen (email/password sign-in, register, logout)
- [ ] 6.10 Implement VideoEditorScreen (trim, speed, aspect ratio, rotation)
- [ ] 6.11 Implement MoveAnalysisScreen (pose overlay, 3D skeleton)
- [ ] 6.12 Implement extended Settings screens (categories, sync status, free space, recently deleted)
- [ ] 6.13 Implement CreateComboScreen (move selector with drag-to-order)
- [ ] 6.14 Implement SyncOnboardingCard
- [ ] 6.15 Implement video repick from within review card
- [ ] 6.16 Implement state picker sheet in review
- [ ] 6.17 Implement schedule review screen (manual override)

## 7. Shared Widgets

- [x] 7.1 Implement CelebrationOverlay (confetti + checkmark animation)
- [x] 7.2 Implement VideoPickerSheet (camera, library, files options)
- [x] 7.3 Implement BottomNavShell (containing tab navigator)
- [x] 7.4 Implement PrimaryButton, SecondaryButton, GhostButton
- [x] 7.5 Implement Pressable (ripple + scale animation wrapper)
- [x] 7.6 Implement ActionTile (icon + title + subtitle + chevron)
- [x] 7.7 Implement StatePill with animations
- [x] 7.8 Implement WipBadge
- [x] 7.9 Implement ColorSettingTile
- [x] 7.10 Implement SettingsListGroup
- [x] 7.11 Implement SettingsGearButton
- [x] 7.12 Implement LoadingStateWidget
- [x] 7.13 Implement SyncProgressBar
- [x] 7.14 Implement Scene3DView (3D skeleton container)
- [x] 7.15 Implement ProvenanceTrailWidget
- [x] 7.16 Implement SourceOriginBadge
- [x] 7.17 Implement MovePhotosSection
- [x] 7.18 Implement NotesSection
- [x] 7.19 Implement ComboStepLine
- [x] 7.20 Implement TimelineNode
- [x] 7.21 Implement ReviewCard (video + move info + assess/rate stages)
- [x] 7.22 Implement DeckCard, CreateDeckSheet
- [x] 7.23 Implement MasteryPrescreen
- [x] 7.24 Implement AppSegmentedControl

## 8. Design System Expansion

- [ ] 8.1 Add accent color theming (color picker + dynamic scheme generation)
- [ ] 8.2 Add viewing mode support (Blue standard, Marker monochrome high-contrast)
- [ ] 8.3 Add font family selection (Inter, Outfit, Poppins, Space Mono, JetBrains Mono)
- [ ] 8.4 Add rating color customization
- [ ] 8.5 Add learning state color customization
- [ ] 8.6 Add grain overlay composable
- [ ] 8.7 Add motion/animation constants (fast01/moderate02/slow01, springGentle/springBouncy)

## 9. Platform-Specific Code

- [ ] 9.1 Implement AppStoragePaths (iOS native documents directory)
- [ ] 9.2 Implement NativeVideoAlbum (Photos album create/save/delete/manage)
- [ ] 9.3 Implement NativeVideoPreview (AVFoundation fast thumbnail generation)
- [ ] 9.4 Implement NativeVideoExport (export video to Photos)
- [ ] 9.5 Implement NativeShareSheet (native UIActivityViewController)
- [ ] 9.6 Implement shake detection (iOS CoreMotion/CMMotionManager)
- [ ] 9.7 Implement platform timer for battle mode (DispatchSourceTimer)
- [ ] 9.8 Implement Android pose detection integration (ML Kit)
- [ ] 9.9 Implement iOS pose detection integration (Vision framework)

## 10. Cloud Sync Engine

- [ ] 10.1 Implement Supabase client setup (Ktor-based)
- [ ] 10.2 Implement metadata sync (push/pull moves, combos, reviews, fsrs_cards)
- [ ] 10.3 Implement video upload/download with progress
- [ ] 10.4 Implement sync operation queue processing
- [ ] 10.5 Implement conflict resolution (last-write-wins with timestamp)
- [ ] 10.6 Implement integrity verification (hash check on download)
- [ ] 10.7 Implement network policy (WiFi-only, metered, offline)
- [ ] 10.8 Implement space manager (local cache limits + cleanup)
- [ ] 10.9 Implement tombstone cleaner
- [ ] 10.10 Implement on-demand video downloader
- [ ] 10.11 Implement legacy asset migration
- [ ] 10.12 Implement safety guard (rate limiting, quota checks)

## 11. E2E Testing & Build

- [ ] 11.1 Create Xcode project structure for iOS target
- [ ] 11.2 Configure Flowdeck build (workspace, scheme, config)
- [ ] 11.3 Write Maestro E2E flows (home screen, add move, review session, settings)
- [ ] 11.4 Write Maestro battle mode E2E flow
- [ ] 11.5 Write Maestro combo CRUD E2E flow
- [ ] 11.6 Run iOS build with Flowdeck and verify
- [ ] 11.7 Run Maestro test suite and verify
- [ ] 11.8 Fix any build/test failures

## 12. OpenSpec Documentation

- [ ] 12.1 Write battle-mode spec
- [ ] 12.2 Write party-mode spec
- [ ] 12.3 Write flow-graph spec
- [ ] 12.4 Write lab-training spec
- [ ] 12.5 Write stats-analytics spec
- [ ] 12.6 Write cloud-sync spec
- [ ] 12.7 Write user-auth spec
- [ ] 12.8 Write video-editor spec
- [ ] 12.9 Write move-analysis spec
- [ ] 12.10 Write combo-library spec
- [ ] 12.11 Write deck-management spec
- [ ] 12.12 Write provenance-system spec
- [ ] 12.13 Write content-addressable-storage spec
- [ ] 12.14 Write settings-extras spec
- [ ] 12.15 Write design-customization spec
- [ ] 12.16 Write expanded data-persistence spec (delta)
- [ ] 12.17 Write expanded review-system spec (delta)
- [ ] 12.18 Write expanded move-library spec (delta)
- [ ] 12.19 Write expanded fsrs-scheduler spec (delta)
- [ ] 12.20 Write expanded navigation spec (delta)
- [ ] 12.21 Write expanded design-system spec (delta)
