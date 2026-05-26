# Design Customization

## Purpose
Full visual customization system allowing users to personalize accent colors, rating/learning-state colors, viewing modes, font selection, and visual texture preferences.

## ADDED Requirements

### Requirement: Accent Color Picker
The system SHALL provide 10 preset accent colors with a System default option. The selected accent color SHALL drive dynamic ColorScheme generation via Material3 tonal palettes derived from the accent.

#### Scenario: Changing accent color
- **WHEN** user taps the Emerald preset in the color grid
- **THEN** SettingsService persists Emerald (#2D9F78) as the accent color, and the entire UI recomposes with a green-tinted ColorScheme

### Requirement: Rating Color Customization
The system SHALL allow per-rating color overrides for Again, Hard, Good, and Easy. Defaults SHALL be maintained from the design system. Changes SHALL reflect immediately without restart.

#### Scenario: Customizing Again color
- **WHEN** user opens AgainColorPicker and selects a custom red (#FF0000)
- **THEN** all Again buttons and indicators across the app display the new red color

### Requirement: Learning State Color Customization
The system SHALL allow per-state color overrides for NEW, LEARNING, and MASTERY. Defaults SHALL be maintained from the design system. Changes SHALL reflect immediately.

#### Scenario: Customizing Learning state color
- **WHEN** user changes Learning state color to teal
- **THEN** all Learning state pills and indicators display teal

### Requirement: Viewing Modes
The system SHALL support two viewing modes: BLUE (standard accent-based theme with filled surfaces) and MARKER (monochrome outline-based theme with high-contrast borders and transparent surfaces).

#### Scenario: Switching to MARKER mode
- **WHEN** user selects MARKER viewing mode
- **THEN** UI recomposes with monochrome palette, 1dp outline borders on cards/buttons, and increased text contrast ratios

### Requirement: Font Selection
The system SHALL support font selection from Inter (default), Outfit, Poppins, Space Mono, JetBrains Mono, and System (SF Pro on iOS, Roboto on Android). Fonts SHALL be loaded via platform expect/actual.

#### Scenario: Changing font to JetBrains Mono
- **WHEN** user taps JetBrains Mono in the font list
- **THEN** all text across the app recomposes in JetBrains Mono font family

### Requirement: Grain Overlay Toggle
The system SHALL provide a toggle to add/subtract a subtle film grain texture overlay across the entire UI. The overlay SHALL render as a full-screen Canvas composable drawing noise at 0.03 opacity.

#### Scenario: Enabling grain overlay
- **WHEN** user toggles grain overlay on
- **THEN** a full-screen noise pattern canvas appears at highest z-index with 0.03 opacity

### Requirement: Settings Persistence
The system SHALL persist all customization values via SettingsService backed by multiplatform-settings. All changes SHALL be reflected immediately without app restart.

#### Scenario: Customization survives restart
- **WHEN** user sets accent to Ruby, font to Poppins, grain on, then kills and relaunches the app
- **THEN** Ruby accent, Poppins font, and grain overlay are all active on launch

## State
```kotlin
data class DesignCustomization(
    val accentColor: ColorHex,
    val ratingColors: Map<Rating, ColorHex>,
    val stateColors: Map<LearningState, ColorHex>,
    val viewingMode: ViewingMode,
    val fontFamily: FontOption,
    val grainOverlayEnabled: Boolean
)

data class ColorHex(val hex: String) // "#RRGGBB" or "#AARRGGBB"

enum class ViewingMode {
    BLUE,    // standard: accent blue + filled surfaces
    MARKER   // monochrome: outline-based, high-contrast borders
}

enum class FontOption {
    INTER, OUTFIT, POPPINS, SPACE_MONO, JETBRAINS_MONO, SYSTEM
}

data class PresetColor(
    val name: String,
    val hex: String,
    val isDefault: Boolean
)

val ACCENT_COLOR_PRESETS = listOf(
    PresetColor("Electric Blue", "#1F5EFF", isDefault = true),
    PresetColor("Emerald", "#2D9F78"),
    PresetColor("Ruby", "#E06D7A"),
    PresetColor("Amethyst", "#8B5CF6"),
    PresetColor("Amber", "#F59E0B"),
    PresetColor("Teal", "#14B8A6"),
    PresetColor("Rose", "#F43F5E"),
    PresetColor("Indigo", "#6366F1"),
    PresetColor("Cyan", "#06B6D4"),
    PresetColor("Orange", "#F97316")
)
```

## UI
```
AppearanceSettingsScreen
├── AccentColorSection
│   ├── SectionLabel ("Accent Color")
│   └── ColorGrid (2-row, 5-per-row preset circles; selected has checkmark border)
├── RatingColorsSection
│   ├── SectionLabel ("Rating Colors")
│   ├── AgainColorPicker (color circle + hex label)
│   ├── HardColorPicker
│   ├── GoodColorPicker
│   └── EasyColorPicker
├── StateColorsSection
│   ├── SectionLabel ("Learning State Colors")
│   ├── NewColorPicker
│   ├── LearningColorPicker
│   └── MasteryColorPicker
├── ViewingModeSection
│   ├── ModeCard("BLUE") -- preview image + "Standard" label
│   └── ModeCard("MARKER") -- preview image + "High Contrast" label
├── FontSection
│   ├── FontRow("Inter") -- sample text "Aa" in font
│   ├── FontRow("Outfit")
│   ├── FontRow("Poppins")
│   ├── FontRow("Space Mono")
│   ├── FontRow("JetBrains Mono")
│   └── FontRow("System")
└── GrainOverlayToggle (switch + "Film Grain" label)
```

## Data Flow
1. User changes accent color → SettingsService.setAccentColor(hex) → BreakdexTheme recomposes with new ColorScheme derived from accent color
2. ColorScheme generation: accent color → tonal palette via Material3 `lightColorScheme`/`darkColorScheme` with primary = accentColor, secondary/tertiary derived via analogous hue shifts
3. Viewing mode change → SettingsService.setViewingMode(mode) → MARKER mode overrides surface colors to near-transparent, adds 1dp outline borders, increases contrast ratios
4. Font change → SettingsService.setFont(fontOption) → Compose TextStyle.fontFamily resolved to loaded font via expect/actual (platform-specific font loading from assets)
5. Grain overlay toggle → full-screen Canvas composable conditionally rendered as highest Z-index, draws Perlin noise pattern at 0.03 opacity
6. All settings reactive via SettingsService.designCustomizationFlow: StateFlow<DesignCustomization> → collected at theme level → recomposition on any change
