## ADDED Requirements

### Requirement: Core table schema
The database SHALL define the following tables in a SQLDelight `.sq` file:

- `moves`: id (TEXT PK), name (TEXT NOT NULL), category (TEXT), learning_state (TEXT DEFAULT 'NEW'), video_path (TEXT), notes (TEXT), move_count (INTEGER DEFAULT 1), created_at (TEXT), updated_at (TEXT)
- `combos`: id (TEXT PK), name (TEXT NOT NULL), description (TEXT), created_at (TEXT)
- `combo_moves`: combo_id (TEXT), move_id (TEXT), sort_order (INTEGER), FOREIGN KEY references
- `fsrs_cards`: id (TEXT PK), entity_id (TEXT), entity_type (TEXT), stability (REAL), difficulty (REAL), due (INTEGER), last_review (INTEGER), reps (INTEGER), lapses (INTEGER), state (INTEGER), elapsed_days (REAL), scheduled_days (REAL)
- `reviews`: id (TEXT PK), card_id (TEXT), rating (TEXT), review_type (TEXT), elapsed_ms (INTEGER), scheduled_ms (INTEGER), reviewed_at (TEXT)
- `decks`: id (TEXT PK), name (TEXT NOT NULL), description (TEXT)
- `deck_moves`: deck_id (TEXT), move_id (TEXT)
- `sets`: id (TEXT PK), name (TEXT NOT NULL), description (TEXT)
- `set_items`: set_id (TEXT), move_id (TEXT), sort_order (INTEGER)

#### Scenario: Tables are created on first launch
- **WHEN** the app launches for the first time
- **THEN** all tables SHALL exist in the SQLite database

### Requirement: Reactive queries
The repository SHALL expose `Flow<List<T>>` for all list queries: all moves, all combos, due cards, category counts, review stats. SQLDelight coroutines extension SHALL be used for Flow-based reactive observation.

#### Scenario: Move list updates reactively
- **WHEN** a new move is inserted
- **THEN** the Flow emitting all moves SHALL emit the updated list

### Requirement: Repository layer
A `BreakdexRepository` class SHALL encapsulate all database operations: CRUD for moves, combos, FSRS cards, reviews, decks, sets. It SHALL provide `processReview()` that combines FSRS scheduling computation with database persistence in a single transaction.

#### Scenario: processReview persists and schedules
- **WHEN** `processReview` is called with a reviewable item and rating
- **THEN** a new review row SHALL be inserted AND the associated fsrs_card SHALL be updated with new stability/difficulty/due
