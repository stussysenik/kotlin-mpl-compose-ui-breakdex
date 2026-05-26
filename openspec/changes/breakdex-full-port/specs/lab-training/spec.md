# Lab Training

## Purpose
Structured training projects (Labs) for focused practice on specific moves or sets. Combines kanban-style progress tracking, milestone management, and an achievement garden that visualizes skill growth across tiers.

## ADDED Requirements

### Requirement: Lab Types and Statuses
The system SHALL support two lab types: PROJECT (free-form training goal) and SET (bound to a specific set of moves). Lab statuses SHALL follow IDEA → ATTEMPTING → LANDED → CLEAN with free status changes by the user.

#### Scenario: Creating a PROJECT lab
- **WHEN** user creates a lab named "Power Month" with type PROJECT
- **THEN** the lab is created with status IDEA and appears in the LabsScreen list

#### Scenario: Moving a lab through statuses
- **WHEN** user changes a lab status from ATTEMPTING to LANDED
- **THEN** LabsDao.updateStatus() persists the change and the lab card moves to the LANDED column on the kanban

### Requirement: Kanban Board View
The system SHALL display labs grouped by status column (idea, attempting, landed, clean) with drag-move support between columns.

#### Scenario: Dragging a card between columns
- **WHEN** user drags a lab card from AttemptingColumn to LandedColumn
- **THEN** the lab's status is updated and the card renders in the LandedColumn

### Requirement: Milestones Per Lab
The system SHALL support an ordered list of milestone titles per lab with checkboxes for completion. Each milestone SHALL store a `completedAt` timestamp.

#### Scenario: Completing a milestone
- **WHEN** user checks off a milestone titled "Learn 3-step"
- **THEN** the milestone's completedAt is set to the current timestamp and the lab card updates its progress fraction

### Requirement: Move Assignments Per Lab
The system SHALL support assigning moves to a lab with sequence ordering via the `lab_moves` table. Moves SHALL display in lab detail with their order number.

#### Scenario: Assigning moves to a lab
- **WHEN** user adds 3 moves to a lab in order: Toprock, 6-step, CC
- **THEN** 3 lab_moves rows are inserted with sequenceIndex 0, 1, 2 respectively

### Requirement: Quick-Log Entries
The system SHALL support timestamped text entries per lab with optional video attachment via the `lab_entries` table. "Clean" status entries SHALL require a video attachment.

#### Scenario: Logging a clean entry with video
- **WHEN** user logs a "Clean" entry with video attached
- **THEN** a lab_entry row is created with the content, videoPath set, and a timestamp

#### Scenario: Logging a clean entry without video
- **WHEN** user attempts to log a "Clean" entry without attaching a video
- **THEN** the system prompts the user to attach a video before saving

### Requirement: Achievement Garden
The system SHALL track per-move achievement tiers: SEED (move created), SPROUTING (5 reviews), GROWING (25 reviews), MASTERED (100 reviews). Tiers SHALL be computed automatically from review count. Tier advancement SHALL fire a celebration animation.

#### Scenario: Achieving MASTERED tier
- **WHEN** a move's review count reaches 100
- **THEN** the achievement transitions to MASTERED, a celebration animation plays, and the garden shows the flower icon

### Requirement: Lab List Display
The system SHALL display labs on LabsScreen with compact cards showing name, type icon, status pill, and milestone progress as X/Y.

#### Scenario: Viewing lab list
- **WHEN** user navigates to LabsScreen with 3 labs at various stages
- **THEN** 3 LabCards display, each with name, type icon, status pill color-coded to status, and "Milestones: 2/5" progress indicator

## State
```kotlin
enum class LabType { PROJECT, SET }

enum class LabStatus { IDEA, ATTEMPTING, LANDED, CLEAN }

enum class AchievementTier(val minReviews: Int) {
    SEED(0),
    SPROUTING(5),
    GROWING(25),
    MASTERED(100)
}

data class Lab(
    val id: String,
    val name: String,
    val labType: LabType,
    val status: LabStatus,
    val createdAt: Long,
    val updatedAt: Long
)

data class Milestone(
    val id: String,
    val labId: String,
    val title: String,
    val completedAt: Long?
)

data class LabMove(
    val labId: String,
    val moveId: String,
    val sequenceIndex: Int
)

data class LabEntry(
    val id: String,
    val labId: String,
    val content: String,
    val videoPath: String?,
    val createdAt: Long
)

data class Achievement(
    val moveId: String,
    val tier: AchievementTier,
    val achievedAt: Long
)
```

## UI
```
LabsScreen
├── LabList
│   └── LabCard (name, type icon, status pill, milestone progress X/Y)
├── FloatingActionButton → CreateLabDialog
└── AchievementGarden
    └── AchievementItem (per move: move name + tier icon + tier label)

LabDetailScreen
├── LabHeader (name, type, status selector)
├── KanbanBoard (horizontal scroll of status columns)
│   ├── IdeaColumn
│   │   └── MoveCard (draggable)
│   ├── AttemptingColumn
│   ├── LandedColumn
│   └── CleanColumn
│       └── CleanEntry (requires video, marked with video icon)
├── MilestoneList
│   ├── MilestoneItem (title + checkbox)
│   └── AddMilestoneButton
├── QuickLogTimeline
│   ├── LogEntry (content + optional video thumbnail + timestamp)
│   └── AddEntryButton
└── AchievementGardenSection
    └── PerMoveAchievement (tier badge + tier name + review count)
```

## Data Flow
1. Labs loaded via LabsDao.getAll() → displayed in LabsScreen list
2. Lab creation → LabsDao.insert() → new lab appears
3. Status change (drag between columns) → LabsDao.updateStatus()
4. Milestone toggle → LabsDao.upsertMilestone()
5. Quick-log entry → LabsDao.insertEntry()
6. Achievement tiers computed by querying review count per move from ReviewsDao; transition triggers CelebrationOverlay if tier advances
7. Achievement state cached in `achievements` table; recalculated on review session end
