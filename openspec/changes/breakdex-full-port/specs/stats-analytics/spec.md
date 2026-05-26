# Stats Analytics

## Purpose
Comprehensive progress tracking dashboard with calendar heatmaps, category mastery breakdowns, streak tracking, and top-move rankings. Provides quantitative insight into training habits and skill development.

## ADDED Requirements

### Requirement: Calendar Heatmap
The system SHALL display a 12-month scrollable calendar heatmap grid where each day cell is colored by review count (white=0, light green=1-5, medium green=6-15, dark green=16+). Month labels and weekday initials SHALL be shown alongside a legend.

#### Scenario: Viewing 3-month review activity
- **WHEN** StatsScreen opens and the user scrolls to 3 months ago
- **THEN** day cells show green intensity proportional to review count, with month labels at the start of each row

### Requirement: Due Card Summary
The system SHALL display the total cards due today broken down by learning state (NEW, LEARNING, MASTERY) with colored dots and counts.

#### Scenario: Viewing due summary
- **WHEN** there are 15 due cards (5 NEW, 8 LEARNING, 2 MASTERY)
- **THEN** the DueSummaryCard shows "15" as a large number with 3 colored dots labeled "5 New / 8 Learning / 2 Mastery"

### Requirement: Category Mastery Percentages
The system SHALL calculate and display the ratio of moves in MASTERY state vs total moves for each category as horizontal progress bars with percentages.

#### Scenario: Viewing category mastery
- **WHEN** the Toprock category has 8 moves and 6 are MASTERY
- **THEN** the CategoryRow shows "Toprock" with a progress bar at 75% and "75%" label

### Requirement: Streak Tracking
The system SHALL track and display current streak (consecutive days with at least 1 review) and longest streak (all-time record). Both SHALL be shown as hero numbers with a flame icon.

#### Scenario: Viewing 12-day streak
- **WHEN** user has reviewed at least 1 card on each of the last 12 consecutive days
- **THEN** the StreakHero displays "12" with a flame icon and "day streak" label, with "Best: 45 days" as the longest streak

### Requirement: Top Moves
The system SHALL display the top 5 moves ranked by total review count, showing move name, category, review count, and current retrievability.

#### Scenario: Viewing top moves
- **WHEN** the top move "6-step" has 347 reviews at 94% retrievability
- **THEN** the TopMovesList shows "#1 6-step - FOOTWORK - 347 reviews - 94%"

### Requirement: Weekly Review Trend
The system SHALL display a bar chart of review counts per day for the last 7 days with labeled bars (M/T/W/etc.).

#### Scenario: Weekly trend with recent activity
- **WHEN** the last 7 days had review counts of [3, 0, 5, 8, 2, 0, 4]
- **THEN** 7 bars render with heights proportional to counts, with the highest bar (8 on Thursday) being the tallest

### Requirement: Reactive Stats
The system SHALL recompute all stats on every review session end and on StatsScreen entry. The StatsBundle SHALL be emitted as a StateFlow.

#### Scenario: Stats update after review
- **WHEN** user completes a review session of 20 cards
- **THEN** stats are recomputed and the StatsBundle StateFlow emits updated values reflecting the newly completed reviews

## State
```kotlin
data class StatsBundle(
    val totalReviews: Long,
    val totalMoves: Long,
    val currentStreak: Int,
    val longestStreak: Int,
    val dueToday: Int,
    val totalCards: Int
)

data class CalendarDay(
    val date: LocalDate,
    val reviewCount: Int,
    val isInMonth: Boolean
)

data class CategoryMastery(
    val category: String,
    val totalMoves: Int,
    val masteredMoves: Int,
    val percentage: Float
)

data class TopMove(
    val moveId: String,
    val moveName: String,
    val category: String?,
    val reviewCount: Int,
    val retrievability: Double
)
```

## UI
```
StatsScreen
├── StreakHero
│   ├── CurrentStreak (large number + flame icon + "day streak")
│   └── LongestStreak (smaller, "Best: X days")
├── DueSummaryCard
│   ├── TotalDue (large number)
│   └── BreakdownByState (3 colored dots: NEW/Learning/Mastery counts)
├── CalendarHeatmap
│   ├── MonthRow (month label + day cells)
│   │   └── DayCell (color-coded by intensity)
│   └── Legend (0 / light / medium / dark swatches)
├── CategoryMasteryList
│   └── CategoryRow (name + progress bar + percentage)
├── WeeklyTrendChart (bar chart, 7 bars, labels M/T/W...)
└── TopMovesList
    └── TopMoveRow (rank, name, category, review count, retrievability pill)
```

## Data Flow
1. On StatsScreen entry, StatsService computes all aggregates from ReviewsDao and FsrsCardsDao
2. Calendar data: query all reviews grouped by date for last 365 days
3. Category mastery: query moves grouped by category, count MASTERY vs total per group
4. Streak computation: scan review dates backwards from today, count consecutive days with at least 1 review; longest streak maintained historically
5. StatsBundle emitted as StateFlow; recomputed on `reviewSessionEnded` event
6. Top moves: SELECT move_id, COUNT(*) FROM reviews GROUP BY move_id ORDER BY COUNT(*) DESC LIMIT 5; join with moves table for names
