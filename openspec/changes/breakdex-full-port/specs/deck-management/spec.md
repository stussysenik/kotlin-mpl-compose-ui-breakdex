# Deck Management

## Purpose
Deck CRUD and deck-based review sessions. Allows users to organize moves into named decks with filter criteria, then review all cards within a deck as a focused session.

## ADDED Requirements

### Requirement: Deck CRUD
The system SHALL support create, rename, and delete operations on decks. Each deck SHALL have a name, optional description, filter criteria, and a session size limit. Deleting a deck SHALL NOT delete the moves within it.

#### Scenario: Creating a deck with filters
- **WHEN** user names a deck "Power Moves", selects POWE category and state=NEW, sets session size to 15, and taps Create
- **THEN** a Deck row is inserted with the specified filters and the deck appears on the Review tab

#### Scenario: Deleting a deck
- **WHEN** user deletes a deck with 20 moves
- **THEN** the deck and its deck_moves entries are removed, but all 20 moves remain in the database

### Requirement: Deck Filter Criteria
The system SHALL support filter criteria including category filter, learning state filter (NEW/LEARNING/MASTERY/ALL), and tag filter. Any null filter SHALL match all values.

#### Scenario: Filtering by category and state
- **WHEN** a deck has filterCategories=["TOPROCK","FOOTWORK"] and filterStates=[MASTERY]
- **THEN** only moves in Toprock or Footwork categories with MASTERY learning state are included in the deck session

### Requirement: Session Size Limit
The system SHALL enforce a configurable maximum number of cards per deck session (default 20, range 5-50). The deck SHALL stop presenting cards when this limit is reached.

#### Scenario: Session size limit at 10
- **WHEN** a deck has sessionSizeLimit=10 but 25 due cards match its filters
- **THEN** only the first 10 due cards are presented in the review session

### Requirement: Deck-Based Review
The system SHALL provide a "Review Deck" button that opens a review session scoped to the deck's filtered move set, using the FSRS scheduler with the deck's per-deck params if configured.

#### Scenario: Starting a deck review
- **WHEN** user taps "Review Deck" on a deck card showing 5 due moves
- **THEN** a review session starts with those 5 cards, scoped to the deck's filtered moves

### Requirement: Deck Card Display
The system SHALL display deck cards showing the deck name, move count within filter, due count, and last reviewed date on the Review tab alongside the default "All Due" option.

#### Scenario: Viewing deck stats
- **WHEN** a deck named "Foundations" has 12 moves (5 due, last reviewed 3 days ago)
- **THEN** the DeckCard displays "Foundations", "12 moves", "5 due", and "Last: 3d ago"

### Requirement: Empty Deck State
The system SHALL show an "Add moves to this deck" prompt with a link to the move library when a deck has no matching moves.

#### Scenario: Empty deck
- **WHEN** a user opens a newly created deck with no moves matching its filter criteria
- **THEN** an empty state prompt appears with text "Add moves to this deck" and a navigation link to the move library

## State
```kotlin
data class Deck(
    val id: String,
    val name: String,
    val description: String?,
    val filterCategories: List<String>?,   // null = all categories
    val filterStates: List<LearningState>?, // null = all states
    val filterTags: List<String>?,
    val sessionSizeLimit: Int,             // default 20
    val createdAt: Long,
    val updatedAt: Long?
)

data class DeckWithStats(
    val deck: Deck,
    val moveCount: Int,
    val dueCount: Int,
    val lastReviewedAt: Long?
)
```

## UI
```
ReviewTab
├── DefaultSessionCard ("All Due", total due count, "Start Session")
├── DeckList
│   └── DeckCard (name, move count, due count, last reviewed, "Review" button)
└── CreateDeckFAB → CreateDeckSheet

CreateDeckSheet
├── DeckNameField
├── DescriptionField
├── FilterSection
│   ├── CategoryChips (multi-select from existing categories)
│   ├── StateChips (NEW / LEARNING / MASTERY / ALL)
│   └── TagChips (multi-select from existing labels)
├── SessionSizeSlider (5-50, labeled)
└── CreateButton

DeckDetailScreen (optional, from tap on DeckCard)
├── DeckHeader (name, description)
├── FilterDisplay ("Showing: X categories, Y states")
├── MoveList (filtered preview)
├── ReviewButton
└── DeleteButton → DeleteConfirmDialog
```

## Data Flow
1. Deck creation → DecksDao.insert(deck) → deck appears in review tab
2. "Review Deck" button queries DecksDao.getFilteredMoveIds(deckId) → join deck_moves with moves, apply filters → get set of move IDs
3. Filtered IDs passed to FsrsCardsDao.getDueByEntityIds(moveIds) → returns due fsrs_cards for those moves
4. Session starts with up to sessionSizeLimit cards; review proceeds same as standard review flow but card pool is deck-constrained
5. Delete deck → DecksDao.delete(deckId) + DecksDao.clearDeckMoves(deckId); moves unaffected
6. Deck stats (moveCount, dueCount) computed via DecksDao.getDeckStats(deckId) query
