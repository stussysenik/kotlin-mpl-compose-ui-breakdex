# Combo Library

## Purpose
Full CRUD for breakdance combos (sequences of moves). Users assemble moves in order, preview the sequence, and manage their combo library alongside the move arsenal.

## ADDED Requirements

### Requirement: Combo CRUD
The system SHALL support create, read, update, and delete operations on combos. Each combo SHALL have a name, optional description, and an ordered list of moves stored in the `combo_moves` table with sequenceIndex.

#### Scenario: Creating a combo
- **WHEN** user fills a combo name and taps Create from the bottom sheet
- **THEN** a new Combo row is inserted, and the user is navigated to ComboDetailScreen with empty steps

#### Scenario: Deleting a combo
- **WHEN** user taps Delete on a combo and confirms in the dialog
- **THEN** the combo row and all associated combo_moves rows are deleted

### Requirement: Move Selector
The system SHALL provide a modal sheet listing all moves with search. Tapping a move adds it to the combo with a sequence order badge.

#### Scenario: Adding moves via selector
- **WHEN** user opens MoveSelectorSheet, searches "windmill", and taps a move
- **THEN** the move is appended to the combo's step list with the next available sequenceIndex

### Requirement: Drag-to-Order
The system SHALL support drag-to-reorder of combo steps via long-press on a drag handle. On drop, sequenceIndexes SHALL be recomputed with a spring animation.

#### Scenario: Reordering steps
- **WHEN** user long-presses step 3 and drags it above step 2
- **THEN** sequence indexes are recomputed (old step 2 becomes 3, dragged step becomes 2) and the change is written to the database

### Requirement: Step Timeline
The system SHALL display a vertical timeline UI showing each ComboStep with move name, sequence number, connecting lines, and a tap-to-preview video overlay.

#### Scenario: Previewing a step video
- **WHEN** user taps a step in the timeline
- **THEN** a video preview overlay plays the move's video at that step position

### Requirement: Combo Video Assembly Placeholder
The system SHALL display a grayed-out "Assemble Video" button with a "Coming Soon" tooltip. No video assembly SHALL be performed.

#### Scenario: Viewing the future feature hint
- **WHEN** user views a combo with 2+ steps
- **THEN** the AssembleVideoButton is visible but disabled with a tooltip explaining "Coming Soon"

### Requirement: Combo List Grid
The system SHALL display all combos in a grid or list view showing name, move count, and last updated time. Tapping a card SHALL navigate to ComboDetailScreen.

#### Scenario: Viewing combo list
- **WHEN** user navigates to ComboListScreen with 3 existing combos
- **THEN** 3 ComboCards are displayed, each showing the combo name, move count badge, and relative "updated 2 days ago" text

## State
```kotlin
data class Combo(
    val id: String,
    val name: String,
    val description: String?,
    val createdAt: Long,
    val updatedAt: Long?
)

data class ComboStep(
    val comboId: String,
    val moveId: String,
    val sequenceIndex: Int,
    val moveName: String,      // denormalized for display
    val moveVideoPath: String? // denormalized for display
)

data class ComboDetailState(
    val combo: Combo,
    val steps: List<ComboStep>,
    val isEditing: Boolean,
    val showMoveSelector: Boolean
)
```

## UI
```
ComboListScreen
├── SearchBar (filter by name)
├── ComboGrid (or list)
│   └── ComboCard (name, move count badge, updatedAt relative)
└── FAB → CreateComboSheet

CreateComboSheet (modal bottom sheet)
├── NameField
├── DescriptionField
└── CreateButton

ComboDetailScreen
├── ComboHeader (name, description, edit pencil icon)
├── StepTimeline
│   ├── TimelineNode (numbered circle)
│   ├── StepCard (move name, category pill, tap → video preview)
│   ├── ConnectingLine (vertical dotted line between nodes)
│   └── DragHandle (long-press to reorder)
├── AddMoveButton → MoveSelectorSheet
├── AssembleVideoButton (disabled, "Coming Soon")
└── ActionRow
    ├── EditButton → toggles edit mode
    └── DeleteButton → DeleteConfirmDialog

MoveSelectorSheet
├── SearchField
├── MoveList (filtered, each with add icon)
└── DoneButton

ReorderState (during drag)
├── draggedIndex: Int
├── targetIndex: Int
└── offsetY: Float
```

## Data Flow
1. ComboListScreen loads all combos via CombosDao.getAll() → displayed as cards
2. Create combo → CombosDao.insert() → navigates to ComboDetailScreen with empty steps
3. Add move → MoveSelectorSheet shown → user selects move → ComboStep inserted via CombosDao.insertStep() with next sequenceIndex
4. Drag-to-reorder → sequenceIndexes recomputed on drop → CombosDao.updateStepOrder() batch update
5. Delete combo → CombosDao.delete() + CombosDao.deleteStepsForCombo() cascade
6. Step tap → video preview overlay plays move's video from videoPath
7. Combo detail queries `combo_moves` JOIN `moves` to get denormalized step display data
