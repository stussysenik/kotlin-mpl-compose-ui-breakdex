# Navigation Delta

## Purpose
Adds modal and full-screen route types to support the expanded feature set beyond the core tab-based navigation.

## MODIFIED Requirements

### Requirement: New Route Types (was: Tab-only navigation)
The system SHALL extend Voyager navigation beyond the 4 core tab screens (Arsenal, Add, Drill, Settings) to include full-screen push routes and modal routes.

#### Scenario: Pushing a full-screen route
- **WHEN** user taps a combo card in ComboListScreen
- **THEN** ComboDetailRoute(comboId) is pushed onto the active tab's navigator stack

#### Scenario: Presenting a modal route
- **WHEN** user taps "Battle Mode" from the Arsenal tab
- **THEN** BattleRoute is presented as a full-screen modal independent of the tab stack, with its own back stack that dismisses on back

### Requirement: Full-Screen Push Routes
The system SHALL add 10 full-screen push routes: MoveDetailScreen, ComboListScreen, ComboDetailScreen, LabDetailScreen, FlowGraphScreen, StatsScreen, BattleResultsScreen, RecentlyDeletedScreen, AppearanceSettingsScreen, CategorySettingsScreen. All SHALL be pushed via `parentNavigator.push(route)` on the active tab's navigator.

#### Scenario: Navigating to StatsScreen
- **WHEN** user taps "Stats" from the settings or drill tab
- **THEN** StatsRoute is pushed as a full-screen route within the tab's navigation stack

### Requirement: Modal Routes
The system SHALL add 11 modal routes: BattleScreen, PartyScreen, AuthScreen, VideoEditorScreen, MoveAnalysisScreen, CreateComboSheet, CreateDeckSheet, SyncOnboardingCard, VideoPickerSheet, MoveSelectorSheet, StatePickerSheet. Modal routes SHALL use Voyager's `Navigator(parentNavigator)` with full-screen modal presentation. Bottom sheets SHALL be presented via `SheetHost` composable with Voyager's `BottomSheetNavigator`.

#### Scenario: Presenting a bottom sheet
- **WHEN** user taps "Add Move" in ComboDetailScreen
- **THEN** MoveSelectorSheet is presented as a modal bottom sheet via BottomSheetNavigator

#### Scenario: Dismissing a modal
- **WHEN** user taps the back gesture on a modal route
- **THEN** the modal dismisses and the previous screen is revealed

### Requirement: Route Parameters
The system SHALL pass parameters (moveId, comboId, etc.) via constructor arguments to route data classes. Modal routes SHALL return results via Kotlin channels or savedStateHandle pattern (callback lambdas passed in route constructor).

#### Scenario: Passing move ID to detail screen
- **WHEN** MoveDetailRoute(moveId="abc123") is pushed
- **THEN** the detail screen receives "abc123" and loads that specific move's data

#### Scenario: Returning result from modal
- **WHEN** VideoEditorScreen finishes editing and returns a new video path
- **THEN** the result is received via the callback lambda and the calling screen updates accordingly

## State
```kotlin
// Voyager route classes
data object BattleRoute : ModalRoute
data object PartyRoute : ModalRoute
data object AuthRoute : ModalRoute
data class VideoEditorRoute(val sourcePath: String) : ModalRoute
data class MoveAnalysisRoute(val videoPath: String) : ModalRoute
data class StatsRoute : FullScreenRoute
data class FlowGraphRoute : FullScreenRoute
data class ComboListRoute : FullScreenRoute
data class ComboDetailRoute(val comboId: String) : FullScreenRoute
data class LabDetailRoute(val labId: String) : FullScreenRoute
data class AppearanceSettingsRoute : FullScreenRoute
data class CategorySettingsRoute : FullScreenRoute
data class RecentlyDeletedRoute : FullScreenRoute
```

## Data Flow
1. Modal routes use Voyager's `Navigator(parentNavigator)` with full-screen modal presentation; modal has its own back stack that dismisses on back
2. Full-screen push routes pushed via `parentNavigator.push(route)` on the active tab's navigator
3. Bottom sheets presented via `SheetHost` composable with Voyager's `BottomSheetNavigator`
4. Route parameters (moveId, comboId, etc.) passed via constructor arguments to route data classes
5. Result passing: modal routes return results via Kotlin channels or savedStateHandle pattern (callback lambdas passed in route constructor)
