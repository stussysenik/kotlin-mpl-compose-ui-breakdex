# Battle Mode

## Purpose
Head-to-head timed practice mode where users review moves against a countdown timer, earning scores and streaks. Provides structured pressure training with difficulty-scaled timing and detailed result breakdowns.

## ADDED Requirements

### Requirement: Timer Countdown
The system SHALL display a countdown timer from the selected difficulty (30s/45s/60s) with a circular progress indicator that shifts color green-to-amber-to-red below 10 seconds remaining.

#### Scenario: Timer runs down from 30 seconds
- **WHEN** user selects BLITZ_30 difficulty and starts a battle
- **THEN** a 30-second countdown timer ring displays with circular progress, turning amber at 10s remaining, then red at 5s remaining

### Requirement: Streak Counter
The system SHALL increment a streak counter on consecutive Again, Hard, or Good ratings and reset the streak to 0 on a missed review or forfeit.

#### Scenario: Building a streak
- **WHEN** user rates 3 consecutive moves with Good
- **THEN** the streak counter displays 3, and the score multiplier remains 1x (below 5 streak)

#### Scenario: Streak break on forfeit
- **WHEN** user is on a 7-streak and taps Forfeit
- **THEN** the streak resets to 0 and the session transitions to Results

### Requirement: Score Computation
The system SHALL compute score per rating (Again=1, Hard=2, Good=3) multiplied by the streak multiplier (1x at 0, 2x at 5, 3x at 10). Easy rating SHALL NOT be available in battle mode.

#### Scenario: Score with streak multiplier
- **WHEN** user has a 12-streak (3x multiplier) and rates Good (base 3)
- **THEN** 9 points are added to the current score

### Requirement: Difficulty Selection
The system SHALL provide difficulty selection before match start: 30s (blitz), 45s (standard), 60s (endurance).

#### Scenario: Selecting endurance difficulty
- **WHEN** user taps 60s tile on the DifficultySelector
- **THEN** BattleState transitions to Ready with BattleConfig(ENDURANCE_60) and the start button becomes available

### Requirement: Forfeit Confirmation
The system SHALL display a confirmation dialog "End session?" with Resume and End options when forfeit is triggered.

#### Scenario: Forfeit confirmed
- **WHEN** user taps End in the forfeit dialog
- **THEN** BattleState transitions to Results with current score preserved

#### Scenario: Forfeit cancelled
- **WHEN** user taps Resume in the forfeit dialog
- **THEN** the dialog dismisses and the battle timer continues

### Requirement: Results View
The system SHALL display a results view after timer expiration or forfeit showing: score, streak peak, moves reviewed, and accuracy distribution. Results SHALL persist to the `battle_results` table.

#### Scenario: Viewing results after timer expires
- **WHEN** the 45s timer expires mid-session
- **THEN** BattleState transitions to Results, displaying the final score, peak streak, moves reviewed count, and a stacked rating distribution bar

## State
```kotlin
data class BattleConfig(
    val difficulty: BattleDifficulty // BLITZ_30, STANDARD_45, ENDURANCE_60
)

enum class BattleDifficulty(val durationMs: Long) {
    BLITZ_30(30_000), STANDARD_45(45_000), ENDURANCE_60(60_000)
}

sealed class BattleState {
    data object Idle : BattleState()
    data class Ready(val config: BattleConfig) : BattleState()
    data class Active(
        val config: BattleConfig,
        val elapsedMs: Long,
        val score: Int,
        val streak: Int,
        val peakStreak: Int,
        val reviewsCompleted: Int,
        val currentMove: MoveDisplay,
        val ratings: List<Rating>
    ) : BattleState()
    data class Scoring(
        val config: BattleConfig,
        val score: Int,
        val streak: Int,
        val peakStreak: Int,
        val reviewsCompleted: Int,
        val currentMove: MoveDisplay,
        val selectedRating: Rating
    ) : BattleState()
    data class Results(
        val config: BattleConfig,
        val score: Int,
        val peakStreak: Int,
        val reviewsCompleted: Int,
        val ratingDistribution: Map<Rating, Int>,
        val completedAt: Long
    ) : BattleState()
}

data class BattleResult(
    val id: String,
    val difficulty: BattleDifficulty,
    val score: Int,
    val movesReviewed: Int,
    val longestStreak: Int,
    val durationMs: Long,
    val completedAt: Long
)
```

## UI
```
BattleScreen
├── DifficultySelector (30s / 45s / 60s tiles)
├── BattleActive
│   ├── TimerRing (circular countdown, color shifts green→amber→red below 10s)
│   ├── ScoreDisplay (current score + streak badge)
│   ├── ReviewCard (move name, video preview, category)
│   ├── RatingRow
│   │   ├── AgainButton (red, score=1)
│   │   ├── HardButton (amber, score=2)
│   │   └── GoodButton (green, score=3)
│   └── ForfeitButton → ForfeitDialog
└── BattleResults
    ├── ScoreHero (large score number + trophy icon)
    ├── StatsGrid (streak peak, reviews done, accuracy %)
    ├── RatingDistributionBar (stacked colored segments)
    ├── ReviewHistoryList (compact per-move rating dots)
    └── ActionRow (ReplayButton, DoneButton)
```

## Data Flow
1. User selects difficulty → BattleState transitions to Ready
2. Start button → BattleState transitions to Active; platform-specific timer (DispatchSourceTimer on iOS, Handler on Android) begins counting down
3. On each rating tap → state transitions to Scoring → score/streak computed → next move dequeued → transition back to Active
4. Timer expires OR user forfeits → state transitions to Results
5. Results persisted to `battle_results` table via BattleResultsDao
6. Battle screen observes elapsedMs via StateFlow from the platform timer
