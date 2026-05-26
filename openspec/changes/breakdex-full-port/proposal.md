## Why

Breakdex-core established the foundational KMP architecture, FSRS-5 scheduler, SQLDelight persistence, and 5 core screens. The breakdex-flutter reference implementation has 40+ services, 15+ feature screens, cloud sync, video editing, pose analysis, battle/party/lab modes, and a full provenance system. Porting the remaining features bridges the gap from MVP to a production-ready training companion, giving KMP users the same depth as Flutter without maintaining two codebases.

## What Changes

- Expand SQLDelight schema from 10 to 24 tables (add battle_results, sync_log, labs, milestones, lab_moves, lab_entries, achievements, aura_links, aura_presets, asset_manifest, asset_copies, sync_providers, sync_operations, provenance_events, move_note_entries)
- 10 new feature screens: Battle, Party, Lab, Stats, ComboList, ComboDetail, FlowGraph, Auth, VideoEditor, MoveAnalysis
- 15+ new shared widgets: CelebrationOverlay, VideoPickerSheet, ActionTile, Pressable, BottomNavShell, TimelineNode, ComboStepLine, SyncProgressBar, etc.
- 20+ services: SettingsService, VideoService, SyncService, AuthService, DeckService, AchievementService, ProvenanceService, CanonicalFolderService, ManagedAlbumService, etc.
- 3 state machines: BattleMachine, MoveDetailMachine (full CRUD), LoadingStateMachine
- Cloud sync engine with multi-provider support (Supabase, GDrive, iCloud, S3)
- Content-addressed video storage with SHA-256 hashing and asset manifest
- iOS native bridges: Photos album, share sheet, video preview/export, app storage paths
- Customization system: accent colors, fonts, viewing modes, rating colors, learning state colors
- 24-table expanded DB with migration strategy

## Capabilities

### New Capabilities
- `battle-mode`: Head-to-head timed practice with scoring, streaks, timer rings, difficulty levels
- `party-mode`: Shake-to-discover random move mode with accelerometer, decelerating cycle animation, spring reveals
- `flow-graph`: Move-to-move transition graph (aura links) with canvas rendering, focus mode, cluster inspection
- `lab-training`: Training projects with kanban boards, sets, milestones, achievement garden, quick-log entries
- `stats-analytics`: Progress tracking with heatmaps, calendar view, due card summaries, category mastery, streak data
- `cloud-sync`: Multi-provider sync engine with Supabase backend, metadata push/pull, video upload/download, tombstone cleaning, integrity verification
- `user-auth`: Supabase email/password authentication, anonymous auth, session management
- `video-editor`: Video trimming with drag handles, speed adjustment (0.5x-2x), aspect ratio cropping, rotation
- `move-analysis`: On-device pose detection (Apple Vision/ML Kit) with 3D skeleton overlay
- `combo-library`: Full combo CRUD with move sequencing, combo list/detail screens
- `deck-management`: Deck CRUD, deck-based review sessions, filter criteria
- `provenance-system`: Event journaling, entity change history, crash recovery, database recovery
- `content-addressable-storage`: SHA-256 content hashing, canonical folder structure, asset manifest/copies, multi-provider copy tracking
- `settings-extras`: Category management with color picker, label customization, data export/import (JSON), recently deleted, free space display
- `design-customization`: Accent color picker, rating color customization, learning state color customization, viewing modes (Blue/Marker), font selection (Inter/Outfit/Poppins/Space Mono/JetBrains Mono)

### Modified Capabilities
- `data-persistence`: Expand from 10 tables to 24, add provenance journal tables, sync engine tables, lab/achievement tables, asset manifest tables. Add DAO-style query organization with dedicated per-entity data access objects.
- `move-library`: Add archive (soft-delete with archive reason), move notes (multiple entries with timestamps), content hash tracking, image paths, managed album asset ID, pose frame data
- `review-system`: Add deck-based review mode, state-picker override sheet, speed cycle (0.5x-2x), loop toggle, review session reconciliation when items change mid-session, shake-to-skip
- `fsrs-scheduler`: Add per-deck FSRS parameter overrides, deck-based card filtering queries, batch process review for multi-card sessions
- `navigation`: Add modal/full-screen routes for battle, video-editor, move-analysis, auth, settings-panel, create-combo
- `design-system`: Add accent color theming, viewing mode variants (Blue/Marker), font family selection, grain overlay support

## Impact

- **Code**: ~150 new Kotlin source files, ~15,000+ LOC across commonMain/androidMain/iosMain
- **Dependencies added**: Ktor client WebSockets (sync streaming), kotlinx-serialization-json (sync serialization), multiplatform-settings (SharedPreferences equivalent)
- **Platform**: iOS requires Photos library entitlements, AVFoundation for video preview/export, CoreMotion for shake detection
- **Build**: Xcode project generation needed for iOS native module linking
- **Data**: Schema migration from v10 to v24 tables, content-addressed video storage migration
- **State**: 3 new state machines, expanded StateFlow providers, background sync worker pattern
