## Why

Breakdancing moves require deliberate practice with spaced repetition to build muscle memory. Existing tools (Anki, general SRS apps) lack domain-specific features: video playback for move review, combo sequencing, motor-skill-optimized scheduling, and a minimalist iA Writer-style UX. Breakdex solves this by providing a cross-platform (Android/iOS) breakdance training companion with a pure FSRS-5 scheduler tuned for motor skill retention at 0.85.

## What Changes

Initial implementation of the core Breakdex application:

- Full KMP (Kotlin Multiplatform) project structure with Compose Multiplatform UI
- iA Writer-inspired design system: warm paper/ink colors, editorial typography, surgical color accents
- Pure Kotlin FSRS-5 spaced repetition algorithm port with forgetting curve R(t) = (1 + t/(9*S))^(-1)
- SQLDelight persistence layer with core tables: moves, combos, fsrs_cards, reviews, decks, training sets
- Voyager tab-based navigation (Arsenal, Add, Drill, Settings)
- Platform video player via expect/actual (ExoPlayer Android stub, AVPlayer iOS stub)
- Koin dependency injection with StateFlow-driven reactive state
- Move catalog with categories, star rating (1-8), video paths, notes
- SRS review workflow with 4-button assessment (Again/Hard/Good/Easy)
- Interaction logging for future analytics

## Capabilities

### New Capabilities
- `design-system`: iA Writer-inspired design tokens (BreakColors, BreakType, BreakTheme), Material3 color schemes, variant-based component styling (ButtonVariant, SurfaceVariant, StatePillVariant), spacing/radius constants
- `fsrs-scheduler`: Pure Kotlin FSRS-5 port with full forgetting curve, stability/difficulty computation, interval fuzzing, w-parameter matrix, learning steps, desired retention 0.85 for motor skills
- `navigation`: Voyager-based TabNavigator with 4 tabs (Arsenal/Add/Drill/Settings), custom BreakTab sealed class, Material3 NavigationBar integration
- `data-persistence`: SQLDelight schema with 10 tables (moves, combos, combo_moves, fsrs_cards, reviews, decks, deck_moves, sets, set_items), Flow-based reactive queries, KMP platform drivers (AndroidSqliteDriver/NativeSqliteDriver)
- `review-system`: SRS review workflow with ReviewScreen state machine, 4-button rating (Again/Hard/Good/Easy), video assessment, completion summary, due card queries filtered by fsrs_cards.due
- `video-player`: Platform-abstracted video player via expect/actual composable, ExoPlayer stub for Android, AVPlayer stub for iOS
- `move-library`: Breakdance move catalog with CRUD, categories, star rating (1-8), video path attachments, notes, learning state tracking (NEW/LEARNING/MASTERY)

### Modified Capabilities
None — initial project.

## Impact

- **Code**: 26 Kotlin source files, 1 SQLDelight schema file, ~1800 LOC across commonMain/androidMain/iosMain
- **Dependencies**: Compose Multiplatform 1.7.1, Voyager 1.1.0-beta03, Koin 4.0.0, SQLDelight 2.0.2, Kotlinx Coroutines 1.9.0, Ktor 3.0.1
- **Platforms**: Android (minSdk 26, targetSdk 35), iOS (arm64, x64, simulator arm64)
- **Build**: Gradle 8.9 with version catalog, KMP plugin 2.1.0
