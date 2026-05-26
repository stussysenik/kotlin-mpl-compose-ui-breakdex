# Design System Delta

## Purpose
Extends the core design system with accent color theming, viewing modes, font selection, rating/state color customization, and grain overlay support.

## MODIFIED Requirements

### Requirement: Accent Color Theming (was: Fixed Electric Blue)
The system SHALL replace the hardcoded `#1F5EFF` accent color in `BreakColors` with a configurable accent color driven by `SettingsService.accentColor`. Ten presets SHALL be available (Electric Blue default, Emerald, Ruby, Amethyst, Amber, Teal, Rose, Indigo, Cyan, Orange). The selected accent SHALL drive dynamic `ColorScheme` generation via Material3 `lightColorScheme()`/`darkColorScheme()` with a tonal palette derived from the accent.

#### Scenario: Changing accent to Ruby
- **WHEN** user selects Ruby (#E06D7A) as the accent color
- **THEN** BreakdexTheme recomposes with a ruby-derived ColorScheme where primary, secondary, and tertiary are derived via analogous hue shifts from the ruby base

#### Scenario: Default accent on fresh install
- **WHEN** the app launches for the first time
- **THEN** Electric Blue (#1F5EFF) is the active accent color

### Requirement: Viewing Modes (was: Single visual style)
The system SHALL add a second viewing mode: MARKER (monoOutline). In MARKER mode, surface colors SHALL be overridden to near-transparent, 1dp outline borders SHALL be added to cards and buttons, and text contrast ratios SHALL be increased.

#### Scenario: Switching to MARKER mode
- **WHEN** user selects MARKER viewing mode
- **THEN** all filled-surface components become outlined (transparent fill, 1dp border), state pills switch from filled to outlined, and text contrast is boosted

#### Scenario: BLUE mode preserves original style
- **WHEN** user selects BLUE viewing mode
- **THEN** the standard filled-surface design with accent tints is restored

### Requirement: Font Selection (was: System default only)
The system SHALL replace the default platform typography with configurable font families: Inter, Outfit, Poppins, Space Mono, JetBrains Mono, and System. Fonts SHALL be loaded via Compose `FontFamily` using `expect`/`actual` resource loading from font asset files.

#### Scenario: Font applied globally
- **WHEN** user selects Poppins font in settings
- **THEN** all text composables across the app use Poppins as their font family

#### Scenario: Font loaded per platform
- **WHEN** the app starts
- **THEN** all available font files are loaded from platform-specific asset locations via expect/actual

### Requirement: Rating Colors (was: Fixed)
The system SHALL make per-rating colors (Again, Hard, Good, Easy) user-configurable, replacing hardcoded values in `BreakColors`. Custom hex values SHALL be persisted via SettingsService. Defaults SHALL be maintained from the design system.

#### Scenario: Custom Again color
- **WHEN** user sets Again color to #FF0000
- **THEN** all Again rating buttons and indicators display red #FF0000 instead of the default #C9443A

### Requirement: Learning State Colors (was: Fixed)
The system SHALL make per-state colors (NEW, LEARNING, MASTERY) user-configurable, replacing hardcoded values in `BreakColors`. Custom hex values SHALL be persisted via SettingsService. Defaults SHALL be maintained.

#### Scenario: Custom Mastery color
- **WHEN** user sets Mastery color to #00FF00
- **THEN** all Mastery state pills display green #00FF00 instead of the default #2D9F78

## ADDED Requirements

### Requirement: Grain Overlay (was: Not present)
The system SHALL add an optional film grain overlay rendered as a full-screen Canvas composable at the highest Z-index. The toggle SHALL be controlled via `SettingsService.grainOverlayEnabled`. The grain SHALL render as pre-computed noise at 0.03 opacity.

#### Scenario: Toggling grain overlay on
- **WHEN** user enables grain overlay
- **THEN** a full-screen Canvas drawing noise pattern at 0.03 opacity overlays the entire UI

## State
```kotlin
// New/Modified types
data class ExpandedDesignTokens(
    val accentColor: Color,
    val viewingMode: ViewingMode,
    val fontFamily: FontFamily,
    val grainOverlayEnabled: Boolean
)

fun BreakdexTheme(
    content: @Composable () -> Unit,
    customization: DesignCustomization = SettingsService.instance.designCustomization.value,
) { /* wires all tokens dynamically */ }
```

## Data Flow
1. `BreakdexTheme` composable collects `SettingsService.designCustomizationFlow` as State
2. On any customization change → entire recomposition with new ColorScheme, Typography, Shapes
3. `MARKER` viewing mode overrides `SurfaceColors` and `ButtonColors` functions in design system utility object — checked at each component's color resolution call site
4. Grain overlay rendered via `Box(Modifier.fillMaxSize().zIndex(Float.MAX_VALUE))` with a `Canvas` drawing Perlin noise, only when `grainOverlayEnabled = true`
5. Fonts loaded on app start via `expect fun loadFontFamily(option: FontOption): FontFamily` — resolved per-platform (asset manager on Android, bundle resource on iOS)
