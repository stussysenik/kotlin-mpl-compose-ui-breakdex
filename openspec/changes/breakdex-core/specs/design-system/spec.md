## ADDED Requirements

### Requirement: Color tokens
The design system SHALL provide light and dark color schemes via `BreakColors` object.
Light theme SHALL use warm paper tones (bg `#F8F7F4`, card `#FFFFFF`, text `#1A1A1A`).
Dark theme SHALL use ink tones (bg `#0D0D0D`, card `#171717`, text `#F0F0F0`).
A single accent color (`#1F5EFF` electric blue) SHALL be used for interactive elements.
Learning states SHALL have distinct colors: New (red `#E06D7A`), Learning (blue `#4B8BFF`), Mastery (green `#2D9F78`).
Review actions SHALL have distinct colors: Again (red `#C9443A`), Hard (amber `#C4841D`), Good (green `#2D824D`), Easy (teal `#1A9E9A`).

#### Scenario: Light theme renders correctly
- **WHEN** the application is in light mode
- **THEN** the background SHALL be `#F8F7F4` and text SHALL be `#1A1A1A`

### Requirement: Typography tokens
The design system SHALL provide editorial-grade typography via `BreakType` object with the following scale: displayLarge (32sp Bold), headline (24sp Bold), title (20sp SemiBold), body (16sp Normal), bodySmall (14sp), caption (13sp Medium), label (12sp SemiBold). Body text SHALL be 16sp at normal weight as the baseline. Hierarchy SHALL be communicated primarily through weight rather than size jumps.

#### Scenario: Typography scale is applied
- **WHEN** a screen uses `BreakType.body`
- **THEN** the font size SHALL be 16sp with normal weight

### Requirement: Theme composable
The system SHALL provide `BreakdexTheme` composable that wires color scheme, typography, and shapes. Material3 `ColorScheme` SHALL be constructed from `BreakColors` for both light and dark modes. Custom shapes SHALL be provided via `BreakShapes` (small=8dp, medium=12dp, large=16dp radii). Content padding SHALL be provided via `BreakContentPadding` (screen, card, tight variants).

#### Scenario: Theme wraps content correctly
- **WHEN** `BreakdexTheme` wraps any composable
- **THEN** the composable SHALL inherit the correct color scheme, typography, and shapes

### Requirement: Component variant styling
The design system SHALL provide CVA-style variant enums and helper composables: `ButtonVariant` (PRIMARY, SECONDARY, GHOST), `SurfaceVariant` (ELEVATED, FILLED, OUTLINED), `StatePillVariant` (NEW, LEARNING, MASTERY). Helper functions `buttonColors()`, `surfaceColors()`, `statePillColor()`, `ratingColor()` SHALL map variants to concrete colors.

#### Scenario: StatePill renders with correct color
- **WHEN** a StatePill with variant LEARNING is rendered
- **THEN** its background color SHALL be `#4B8BFF`
