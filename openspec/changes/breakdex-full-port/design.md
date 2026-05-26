## Context

Breakdex-full-port extends the breakdex-core architecture with 15+ feature screens, a multi-provider sync engine, content-addressed video storage, and platform-native iOS bridges. The reference implementation (breakdex-flutter) uses Riverpod + Drift + GoRouter + Supabase. This port maps each Flutter pattern to its KMP equivalent while preserving the DOP (Data-Oriented Programming) philosophy: immutable data classes, separation of code from data, StateFlow-driven reactive UI, and finite state machines for complex flows.

Constraints from breakdex-core still apply:
- 100% Compose Multiplatform shared UI (no SwiftUI/XML)
- Single SQLite DB via SQLDelight
- Pure Kotlin FSRS-5
- Voyager navigation, Koin DI
- iA Writer minimalism as visual north star

## Goals / Non-Goals

**Goals:**
- Feature parity with breakdex-flutter for all 15+ screens and 40+ services
- Content-addressed video storage with SHA-256 hashing and canonical folder hierarchy
- Multi-provider cloud sync (Supabase + GDrive + iCloud + S3)
- iOS native bridge pattern (Photos album, share sheet, video preview/export)
- State machine-driven battle and move-detail flows
- Customizable design system (accent colors, fonts, viewing modes, rating colors)
- Comprehensive settings (categories, labels, data export/import, recently deleted)

**Non-Goals:**
- Real-time multiplayer — battle mode is local pass-and-play only
- Server-side sync infrastructure — Supabase provides the backend
- Web/desktop targets — Android + iOS only
- On-device ML model training — pose detection uses platform APIs
- Full text search — SQLite LIKE queries suffice for MVP

## Decisions

### 7. Repository layer: DAO delegation over monolithic repository
**Choice:** Split BreakdexRepository into per-entity DAO interfaces (MovesDao, CombosDao, ReviewsDao, FsrsCardsDao, DecksDao, LabsDao, AchievementsDao, AuraDao, SetsDao, AssetManifestDao, ProvenanceEventsDao, SyncOperationsDao, SyncProvidersDao) backed by SQLDelight queries, with a single Repository facade for cross-cutting operations (processReview).
**Rationale:** The Flutter codebase has 16 DAO files, each with ~5-15 queries. A monolithic repository with 100+ methods is unmaintainable. DAOs isolate query logic per entity. The Repository facade handles transactions that span multiple entities (e.g., processReview touches fsrs_cards + reviews + moves).
**Alternatives:** Single repository (scales poorly at 100+ methods), Use Case layer (unnecessary indirection for CRUD-heavy app)

### 8. State machines over boolean flags
**Choice:** Sealed-class state machines for Battle (idle/ready/active/scoring/results), MoveDetail (idle/renaming/savingName/confirmingDelete/deleting/gone), and LoadingState (idle/loading/downloading/ready/timeout/error/retrying).
**Rationale:** State machines make impossible states unrepresentable. The battle screen alone has 6+ states with timer, scoring, and streak concerns. Boolean flags produce illegal combinations (isActive && isFinished == true). Sealed classes with pure transition functions ensure every path is explicit.
**Alternatives:** Enum states with when exhaustiveness (less expressive for carrying associated data), MutableStateFlags (illegal states compilable)

### 9. SettingsService over DataStore/Settings
**Choice:** Custom SettingsService backed by multiplatform-settings library (NSUserDefaults on iOS, SharedPreferences on Android) with reactive StateFlow wrappers.
**Rationale:** Breakdex has 20+ user-configurable settings (theme, font, accent color, viewing mode, rating colors, learning state colors, categories, labels, review speed, loop toggle). A dedicated service with typed accessors, default values, and StateFlow reactivity is cleaner than raw SharedPreferences calls scattered across screens. Multiplatform-settings provides the underlying platform storage.
**Alternatives:** DataStore (Android-only), raw SharedPreferences/NSUserDefaults (no type safety), Settings (too simple for complex defaults)

### 10. Supabase SDK via Ktor over direct REST
**Choice:** Use supabase-kt (Supabase Kotlin Multiplatform SDK) for auth and database operations, with Ktor for direct storage API calls when needed.
**Rationale:** supabase-kt provides typed GoTrue client, Realtime subscriptions, and PostgREST query builder. For video upload/download to Supabase Storage, Ktor's multipart and streaming support is more reliable.
**Alternatives:** Raw Ktor REST (more manual work for auth flows), Firebase SDKs (Android-only)

### 11. Content-addressed video storage
**Choice:** SHA-256 hash of video file determines canonical path: `Documents/.breakdex-master/videos/{prefix}/{suffix}.mp4` where prefix = hash.substring(0,2) and suffix = hash.substring(2). AssetManifest table maps hash to metadata. AssetCopies tracks per-provider locations.
**Rationale:** Eliminates duplicate storage when the same video is attached to multiple moves. Content hashing provides integrity verification. The two-level prefix directory prevents filesystem inode bottlenecks. Two-copy minimum policy (1 local + 1 cloud) prevents data loss.
**Alternatives:** UUID-based filenames (duplicates possible), direct DB BLOBs (poor performance for video), flat directory (filesystem limits)

### 12. Native bridge via expect/actual + interface delegation
**Choice:** Define NativeBridge interface in commonMain with platform-specific implementations. Use expect/actual for the top-level bridge creation, but interface-based delegation for individual capabilities (NativeVideoAlbum, NativeShareSheet, NativeVideoExport, NativeVideoPreview, AppStoragePaths).
**Rationale:** A single monolithic expect/actual for "platform" creates a god object. Interface-per-capability allows testable, composable platform code. Each capability gets its own expect/actual or interface + default implementation.
**Alternatives:** Single Platform expect/actual (god object anti-pattern), Koin platform modules with actual bindings (valid but less explicit)

### 13. Sync engine: Operation queue pattern
**Choice:** SyncOperations table as a queue. Mutations create operations (CREATE/UPDATE/DELETE/UPLOAD/DOWNLOAD). Background worker processes the queue: dequeue -> execute -> mark complete/retry. TombstoneCleaner sweeps completed operations after TTL.
**Rationale:** Operation queue provides durability (operations survive app kill), retry logic (exponential backoff per operation), ordering (priority field), and observability (status column). This is more robust than a monolithic sync-all function.
**Alternatives:** Monolithic sync (one failure blocks everything), Change Data Capture (requires DB triggers, complex)

### 14. Maestro over Espresso/XCUITest for E2E
**Choice:** Maestro for cross-platform E2E testing. Flowdeck CLI for iOS build + simulator management.
**Rationale:** Maestro provides a single YAML-based test format for both Android and iOS. Flowdeck replaces xcodebuild with a simpler CLI. Both tools are already available in the development environment.
**Alternatives:** Espresso (Android-only), XCUITest (iOS-only), Detox (requires Jest setup)

## Risks / Trade-offs

- **24-table schema migration** — Breaking change from 10-table schema. Mitigation: SQLDelight's schema migration system handles additive migrations. All existing data is preserved.
- **supabase-kt maturity** — The KMP SDK is newer than the Dart version. Mitigation: fallback to raw Ktor REST calls for complex operations. Core auth flow is well-tested.
- **Video performance on Compose** — Native video embedding in Compose Multiplatform is less mature than Flutter's video_player. Mitigation: expect/actual wrapping AVPictureInPictureController/ExoPlayer SurfaceView. Placeholder icon as graceful degradation.
- **Content-addressed storage migration** — Existing videos use UUID paths. Migration to hash-based paths requires re-hashing all videos. Mitigation: run migration once on first launch after update. Legacy paths remain valid during transition.
- **Battle mode timer precision** — Kotlin Coroutines delay() has millisecond precision but no real-time guarantees. Mitigation: use expect/actual with platform-specific timer (DispatchSourceTimer on iOS, Handler on Android) for sub-second accuracy.
- **Sync queue growth** — Offline users accumulate queued operations. Mitigation: max queue size (5000), oldest-first pruning, size-based warning in settings.
