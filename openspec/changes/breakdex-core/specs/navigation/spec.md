## ADDED Requirements

### Requirement: Tab-based navigation
The system SHALL provide a bottom tab bar with 4 tabs using Voyager's `TabNavigator`: Arsenal (move library), Add (new move creation), Drill (SRS review session), Settings (app configuration). Each tab SHALL be defined as a `BreakTab` sealed class instance with an icon from Material Icons Rounded and a display label.

#### Scenario: All four tabs are visible
- **WHEN** the app launches
- **THEN** the bottom navigation bar SHALL display Arsenal, Add, Drill, and Settings tabs

### Requirement: Tab state persistence
Each tab SHALL maintain its own navigation stack independently. Switching tabs SHALL preserve the state of previously visited tabs. The active tab indicator SHALL use Material3 `NavigationBar` styling with correct icon tinting.

#### Scenario: Tab state is preserved
- **WHEN** user navigates from Arsenal to Add and back to Arsenal
- **THEN** the Arsenal screen SHALL be in the same scroll position as when left

### Requirement: Screen navigation within tabs
The system SHALL support pushing detail screens within tabs: MoveDetailScreen from Arsenal, ComboDetailScreen from Arsenal. The navigator SHALL provide standard back navigation via Voyager's built-in back button handling.

#### Scenario: Detail screen navigates back
- **WHEN** user taps a move in the Arsenal list
- **THEN** MoveDetailScreen SHALL be pushed onto the Arsenal tab stack
- **WHEN** user presses back on MoveDetailScreen
- **THEN** the Arsenal list SHALL be revealed
