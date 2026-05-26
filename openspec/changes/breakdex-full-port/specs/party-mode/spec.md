# Party Mode

## Purpose
Shake-to-discover mode that cycles through random moves with a decelerating animation, revealing each with a spring bounce. Turns move discovery into a playful, slot-machine-style experience.

## ADDED Requirements

### Requirement: Accelerometer-Driven Cycling
The system SHALL detect a shake via platform accelerometer and trigger a cycling animation that decelerates from 60ms per frame to 260ms per frame over 5.5 seconds, cycling through random move names during the animation.

#### Scenario: Shake triggers cycle
- **WHEN** user shakes the device in IDLE phase
- **THEN** PartyPhase transitions to CYCLING, a random move name displays every frame starting at 60ms intervals and decelerating to 260ms over 5.5s

### Requirement: Progress Bar
The system SHALL display a linear progress bar showing the position within the 5.5s cycling window with a gradient fill.

#### Scenario: Progress during cycle
- **WHEN** the cycle is 2.75 seconds in (halfway)
- **THEN** the CycleProgressBar shows 0.5 fill with gradient

### Requirement: Spring Reveal Animation
The system SHALL play a spring reveal animation on the move card when the cycle ends: scale from 0.8 to 1.0 with spring(damping=0.6, stiffness=200).

#### Scenario: Reveal after cycle
- **WHEN** the 5.5s cycle ends
- **THEN** the MoveRevealCard bounces from 0.8 scale to 1.0 scale with a spring physics animation

### Requirement: 3-Second Lockout
The system SHALL enforce a 3-second lockout after each reveal before the next shake can be detected. The lockout countdown SHALL be displayed on the shake hint UI.

#### Scenario: Lockout prevents re-shake
- **WHEN** user shakes 1 second after a reveal
- **THEN** the shake is ignored, and the ShakeHint displays "2s"

### Requirement: Move Card Display
The system SHALL display the revealed move card showing move name, category pill, learning state pill, embedded video preview, review stats (last review, retrievability).

#### Scenario: Move card after reveal
- **WHEN** a "6-step" move is revealed
- **THEN** the card displays "6-step" in editorial headline, FOOTWORK category pill, MASTERY state pill, a video thumbnail, and "Retrievability: 94%"

### Requirement: Shake Detection
The system SHALL detect shakes via platform-specific accelerometer APIs: CMMotionManager on iOS, SensorManager on Android.

#### Scenario: Shake threshold met
- **WHEN** accelerometer data exceeds the shake threshold (configurable sensitivity)
- **THEN** shakeDetected flag is set and the PartyPhase transitions from IDLE to CYCLING

### Requirement: Card Selection Priority
The system SHALL cycle through due cards first, then fall back to random un-due moves. No score or timer SHALL be involved.

#### Scenario: Cycling through due cards first
- **WHEN** there are 5 due cards and 100 total cards
- **THEN** the first 5 cycling frames show due moves before randomly sampling from the remaining 95

## State
```kotlin
data class PartyState(
    val phase: PartyPhase,
    val currentMove: MoveDisplay?,
    val cycleProgress: Float,        // 0f..1f over 5.5s
    val frameIntervalMs: Long,       // 60 to 260 deceleration
    val lockoutRemainingMs: Long,
    val shakeDetected: Boolean
)

enum class PartyPhase {
    IDLE,              // waiting for shake
    CYCLING,           // rapidly cycling through moves
    REVEALING,         // spring animation playing
    DISPLAYING,        // showing the revealed move (locked)
    LOCKOUT           // lockout period (can also be part of DISPLAYING)
}
```

## UI
```
PartyScreen
├── ShakeHint (device icon + "Shake to discover" / lockout countdown)
├── CycleProgressBar (linear, 5.5s duration, gradient fill)
├── MoveRevealCard
│   ├── CardContainer (spring scale animation on reveal)
│   ├── MoveName (large editorial headline)
│   ├── StatePill (learning state badge)
│   ├── CategoryPill (category tag)
│   ├── VideoPreview (thumbnail with play overlay)
│   └── ReviewStatsRow (retrievability, last review ago)
└── PartyStats (compact: total discovered this session)
```

## Data Flow
1. Accelerometer detects shake → PartyPhase transitions IDLE to CYCLING
2. Cycling coroutine: every `frameIntervalMs` pick random move; frameInterval decelerates (60 to 260ms) over 5.5s via easing function
3. At cycle end → PartyPhase transitions CYCLING to REVEALING; spring animation plays on MoveRevealCard
4. Reveal complete → partyPhase transitions REVEALING to DISPLAYING; lockout timer (3s) starts
5. Lockout expires → partyPhase transitions back to IDLE; next shake allowed
6. Move selection queries due cards first, falls back to random pool
