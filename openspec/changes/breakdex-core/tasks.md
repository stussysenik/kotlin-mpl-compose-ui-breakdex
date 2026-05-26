## 1. Build Configuration

- [x] 1.1 Initialize KMP project with Compose Multiplatform plugin
- [x] 1.2 Configure version catalog (libs.versions.toml) with all dependencies
- [x] 1.3 Configure androidTarget (JVM 17, compileSdk 35, minSdk 26)
- [x] 1.4 Configure iOS targets (iosX64, iosArm64, iosSimulatorArm64)
- [x] 1.5 Add SQLDelight plugin and driver dependencies
- [x] 1.6 Add Voyager, Koin, Ktor, Coroutines, Datetime, UUID deps
- [x] 1.7 Configure gradle.properties (AndroidX, JVM args, code style)

## 2. Design System

- [x] 2.1 Define BreakColors with light/dark palettes, accent, learning state colors
- [x] 2.2 Define BreakType with editorial typography scale
- [x] 2.3 Define BreakSpacing and BreakRadius constants
- [x] 2.4 Implement BreakdexTheme composable with ColorScheme, Typography, Shapes
- [x] 2.5 Implement CVA-style variant enums (ButtonVariant, SurfaceVariant, StatePillVariant)
- [x] 2.6 Implement helper composables (buttonColors, surfaceColors, statePillColor, ratingColor)

## 3. Domain Model

- [x] 3.1 Define core entity data classes (Move, Combo, ComboMove, FsrsCard, etc.)
- [x] 3.2 Define enum classes (LearningState, ReviewRating, ReviewType, FsrsState)
- [x] 3.3 Define ReviewableItem sealed interface with ReviewableMove/ReviewableCombo
- [x] 3.4 Define ReviewableItemWithCard, SrsCoefficients, DueSummary, TotalStateCounts
- [x] 3.5 Implement FSRS-5 scheduler (FsrsScheduler.kt) with full forgetting curve
- [x] 3.6 Implement initCard, reviewCard, getRetrievability, previewIntervals

## 4. Data Persistence

- [x] 4.1 Define SQLDelight schema with all 10 tables
- [x] 4.2 Implement expect/actual DriverFactory for Android and iOS
- [x] 4.3 Implement SQLDelight queries (CRUD, due cards, category filtering, stats)
- [x] 4.4 Implement BreakdexRepository with mapping extensions
- [x] 4.5 Implement processReview() combining FSRS + DB persistence

## 5. Dependency Injection

- [x] 5.1 Define Koin modules (database, repository, scheduler, view models)
- [x] 5.2 Wire Koin at application entry points (MainActivity, MainViewController)

## 6. Navigation

- [x] 6.1 Define BreakTab sealed class with 4 tabs
- [x] 6.2 Implement AppNavigation with TabNavigator and NavigationBar
- [x] 6.3 Wire each tab to its screen

## 7. Screens

- [x] 7.1 Implement HomeScreen (Arsenal tab: due count, categories, recent moves)
- [x] 7.2 Implement AddScreen (move form: name, category, count, notes)
- [x] 7.3 Implement ReviewScreen (start -> assess -> rate -> complete flow)
- [x] 7.4 Implement MoveDetailScreen (move info, FSRS stats, review history)
- [x] 7.5 Implement SettingsScreen (FSRS, appearance, cloud, about)

## 8. Shared Components

- [x] 8.1 Implement PrimaryButton with variant support
- [x] 8.2 Implement RatingButtonRow with colored rating buttons
- [x] 8.3 Implement StatePill (NEW/LEARNING/MASTERY)
- [x] 8.4 Implement SectionHeader, EmptyState, formatInterval

## 9. Video Player

- [x] 9.1 Define expect PlatformVideoPlayer composable in commonMain
- [x] 9.2 Implement Android actual (ExoPlayer stub with placeholder)
- [x] 9.3 Implement iOS actual (AVPlayer stub with placeholder)

## 10. Platform Entry Points

- [x] 10.1 Implement MainActivity (Android: edge-to-edge, Koin, App)
- [x] 10.2 Implement MainViewController (iOS: ComposeUIViewController)
- [x] 10.3 Configure BreakdexApp.swift (iOS: UIViewControllerRepresentable)

## 11. OpenSpec Documentation

- [x] 11.1 Initialize OpenSpec in project
- [x] 11.2 Create breakdex-core change proposal
- [x] 11.3 Write design system spec
- [x] 11.4 Write FSRS scheduler spec
- [x] 11.5 Write navigation spec
- [x] 11.6 Write data persistence spec
- [x] 11.7 Write review system spec
- [x] 11.8 Write video player spec
- [x] 11.9 Write move library spec
- [x] 11.10 Write design document with architectural decisions
- [x] 11.11 Write tasks checklist
