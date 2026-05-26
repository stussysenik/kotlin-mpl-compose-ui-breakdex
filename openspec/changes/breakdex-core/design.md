## Context

Breakdex is a cross-platform breakdance training companion built with Kotlin Multiplatform + Compose Multiplatform. The app targets Android (minSdk 26) and iOS with a shared codebase. The architecture follows DOP (Data-Oriented Programming) principles: immutable data classes, separation of code from data, and StateFlow-driven reactive UI. State is explicitly modeled as finite state machines in review flows and navigation.

Constraints:
- No platform-specific UI — 100% Compose Multiplatform shared UI
- Single SQLite database across both platforms via SQLDelight
- FSRS-5 algorithm must be pure Kotlin (no native math libraries)
- iA Writer minimalism as north star for visual design
- Voyager for navigation (no Jetpack Navigation/NavHost)
- Koin for DI (no Hilt/Dagger)

## Goals / Non-Goals

**Goals:**
- Cross-platform SRS learning tool for breakdance moves and combos
- Pure Kotlin FSRS-5 scheduler tuned for motor skill retention (0.85)
- Offline-first with local SQLite persistence
- Minimalist iA Writer-inspired UI with surgical color use
- Platform video embedding via expect/actual

**Non-Goals:**
- Cloud sync (iCloud/GDrive/S3) — stub provider interface for future
- Labs, achievements, aura, flow graph — secondary features deferred
- Native video recording — requires platform-specific APIs
- Supabase auth — requires API key configuration
- Apple Vision pose detection — ML pipeline, not core
- Real-time multiplayer or shared sessions

## Decisions

### 1. Voyager over Jetpack Navigation
**Choice:** Voyager 1.1.0-beta03 with TabNavigator
**Rationale:** Voyager is the most mature Compose Multiplatform navigation library. It supports tab navigation, screen push/pop, and lifecycle integration out of the box. Jetpack Navigation is Android-only. Decompose was considered but Voyager's simpler API and first-class tab support won out.
**Alternatives:** Decompose (more flexible, steeper learning curve), custom navigation (more control, more work)

### 2. Koin over Hilt/Dagger/Anvil
**Choice:** Koin 4.0.0 with Koin Compose
**Rationale:** Koin is the only DI framework that works identically on Android and iOS in KMP. Hilt is Android-only. Koin's DSL is lightweight, has zero annotation processing (faster builds), and provides first-class Compose integration via `koinInject()`.
**Alternatives:** Manual DI (scales poorly), Hilt (Android-only), Kodein-DI (less ecosystem support)

### 3. FSRS-5 pure Kotlin port over wrapped C/Rust library
**Choice:** Full FSRS-5 implementation in pure Kotlin
**Rationale:** FSRS-5 is algorithmic — no native bindings needed. A pure Kotlin implementation avoids JNI (Android) and cinterop (iOS) complexity. The w-parameter matrix is embedded as a Kotlin array. All math is standard arithmetic (no trig, no matrix ops).
**Alternatives:** Wrapped py-fsrs via Ktor server (requires network), wrapped Rust FSRS via cinterop (complex build setup)

### 4. SQLDelight over Room/Exposed/SwiftData
**Choice:** SQLDelight 2.0.2
**Rationale:** SQLDelight generates typesafe Kotlin from SQL — works identically on Android and iOS. Room is Android-only. Exposed is JVM-only (no iOS). SwiftData is iOS-only. SQLDelight's coroutines extension provides Flow-based reactive queries natively.
**Alternatives:** Room (Android-only), Exposed (JVM-only), raw SQLite drivers (no type safety)

### 5. StateFlow over SharedFlow/Channel
**Choice:** StateFlow for all UI state
**Rationale:** StateFlow is the recommended StateFlow for Compose state observation. It always has a current value (unlike SharedFlow), integrates with `collectAsState()`, and supports structured concurrency with `stateIn()`.
**Alternatives:** SharedFlow (no current value, event-like), Channel (buffer overflow issues), MutableState (Compose-only, not for business logic)

### 6. iA Writer minimalism as design philosophy
**Choice:** Warm paper-toned backgrounds, editorial typography, surgical color
**Rationale:** Breakdance moves require focused visual attention during review. iA Writer's principles — maximize content, minimize chrome — apply directly. Typography is the primary UI element (move names, category labels), so editorial-grade type scale and spacing are critical. Color is reserved for signaling (learning state, review rating) rather than decoration.
**Alternatives:** Material3 default (too generic, high visual noise), dark gaming aesthetic (distracts from learning purpose)

## Risks / Trade-offs

- **SQLDelight query flexibility** — Complex queries require raw SQL rather than a query builder. Mitigation: SQL is well-suited for the relational model here (moves-cards-reviews). Aggregation queries are straightforward.
- **Voyager beta stability** — 1.1.0-beta03 may have edge cases. Mitigation: core navigation needs are simple (4 tabs + detail push). Pin the version and test tab state preservation thoroughly.
- **expect/actual video player** — Native video embedding requires platform-specific ExoPlayer/AVPlayer wiring. Mitigation: stub the actual implementations initially. The interface is small: `PlatformVideoPlayer(videoPath, modifier)`. The placeholder handles empty state gracefully.
- **FSRS-5 parameter tuning** — The default w-parameter matrix is optimized for memory retention (factual knowledge), not motor skills. Mitigation: set default desired retention to 0.85 (lower than Anki's 0.90) to account for motor skill decay. Parameter optimization requires user data — defer to post-MVP.
- **No cloud sync** — Data is device-local. Mitigation: document the provider interface pattern for future sync. Users accept device-local data for training tools.
