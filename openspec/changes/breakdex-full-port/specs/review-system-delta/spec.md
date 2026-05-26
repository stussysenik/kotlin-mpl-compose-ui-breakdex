# Review System Delta

## Purpose
Enhances the core review system with deck-based review mode, a state-picker override sheet, variable speed playback, loop toggle, mid-session reconciliation, and shake-to-skip.

## MODIFIED Requirements

### Requirement: Deck-Based Review Mode (was: All due cards only)
The system SHALL allow review sessions scoped to a specific deck's filtered move set. The session SHALL use `DecksDao.getFilteredMoveIds(deckId)` to apply category, state, and tag filters, and SHALL pick up to `deck.sessionSizeLimit` cards (default 20, configurable 5-50).

#### Scenario: Starting a deck review
- **WHEN** user starts a review from a deck with 30 due cards and sessionSizeLimit=15
- **THEN** 15 cards from the deck's filtered set are loaded for review in place of the global due card pool

#### Scenario: Deck review respects filters
- **WHEN** a deck is filtered to category FOOTWORK and state NEW
- **THEN** only due cards for moves in FOOTWORK category with NEW learning state are included in the review session

### Requirement: Variable Speed Playback (was: Fixed 1x)
The system SHALL allow cycling through video playback speeds by tapping a speed indicator during review. Speeds SHALL cycle in order: 1x → 1.5x → 2x → 0.5x → 1x. The current speed SHALL be displayed as a badge on the video overlay and applied immediately to the PlatformVideoPlayer.

#### Scenario: Cycling speed to 2x
- **WHEN** user taps the speed badge twice (1x → 1.5x → 2x)
- **THEN** the video plays at 2x speed and the badge displays "2x"

### Requirement: Loop Toggle (was: No looping)
The system SHALL add a loop toggle button on the video overlay. When enabled, the video SHALL loop continuously. When disabled, the video SHALL play once and show a replay icon overlay.

#### Scenario: Enabling loop
- **WHEN** user taps the loop toggle
- **THEN** the video loops continuously (AVPlayer.looper on iOS, ExoPlayer repeat mode on Android) and the toggle shows as active

### Requirement: Mid-Session Reconciliation (was: Static session)
The system SHALL check before each card display whether the card's entity still exists and is still due. If deleted or no longer due, the card SHALL be skipped and the next card loaded. If all cards are consumed mid-session, an early completion screen SHALL be shown.

#### Scenario: Card deleted mid-session
- **WHEN** a review session is in progress and the current card's move is deleted externally (e.g., via sync from another device)
- **THEN** the card check detects the move no longer exists, skips the card, and loads the next due card

#### Scenario: Session ends early
- **WHEN** all remaining cards in a 10-card session are no longer due (e.g., due to sync)
- **THEN** an early completion screen appears instead of continuing with an empty queue

## ADDED Requirements

### Requirement: State-Picker Override Sheet (was: No state override)
The system SHALL allow manually overriding a card's learning state during review via a long-press on the state pill. The `StatePickerSheet` modal SHALL present NEW, LEARNING, and MASTERY options. Override SHALL persist to `fsrs_cards.state` and reset the card's stability and difficulty to defaults for the chosen state.

#### Scenario: Overriding to MASTERY
- **WHEN** user long-presses the NEW state pill and selects MASTERY from the sheet
- **THEN** fsrs_cards.state is set to MASTERY, and stability and difficulty are reset to default MASTERY values

### Requirement: Shake-to-Skip (was: No skip mechanism)
The system SHALL allow skipping a card by shaking the device. Skipped cards SHALL be marked with review_type="SKIPPED" and SHALL have no FSRS computation applied, leaving the card's due date unchanged. Shake detection SHALL use the accelerometer (same mechanism as Party Mode). This feature SHALL be configurable in settings.

#### Scenario: Shaking to skip a card
- **WHEN** user shakes the device during a review card and shake-to-skip is enabled
- **THEN** a review with type SKIPPED is inserted, no FSRS computation occurs, and the next card is displayed

#### Scenario: Shake-to-skip disabled
- **WHEN** user shakes the device but shake-to-skip is disabled in settings
- **THEN** the shake is ignored and the current card remains

## State (Delta Types)
```kotlin
data class ReviewSessionConfig(
    val deckId: String?,           // null = all due
    val speed: Float,              // 1.0, 1.5, 2.0, 0.5
    val loopEnabled: Boolean,
    val shakeToSkip: Boolean,
    val maxCards: Int              // session size limit
)

data class ReviewCardDisplaySettings(
    val speed: Float,
    val loopEnabled: Boolean,
    val showStatePill: Boolean
)
```

## Data Flow
1. Deck review start: ReviewSessionConfig created with deckId → `FsrsCardsDao.getDueByEntityIds(deckMoveIds)` replaces global due query
2. Speed tap cycles through speeds: ReviewSessionConfig.speed updated → PlatformVideoPlayer rate updated via parameter
3. Loop toggle: loopEnabled boolean → PlatformVideoPlayer loops when true (AVPlayer.looper on iOS, ExoPlayer repeat mode on Android)
4. State override: StatePickerSheet → `FsrsCardsDao.overrideState(cardId, newState)` → card's FSRS params reset to default for new state
5. Mid-session reconciliation: before each `MoveNext`, check `FsrsCardsDao.getCard(cardId)` → if null or due > now, skip → replenish from queue or end session early
6. Shake detection triggers skipCard(currentCardId) → insert review with type SKIPPED → advance to next card without FSRS update
