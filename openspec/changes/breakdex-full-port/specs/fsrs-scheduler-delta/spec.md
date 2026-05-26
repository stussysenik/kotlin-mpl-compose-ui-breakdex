# FSRS Scheduler Delta

## Purpose
Adds per-deck FSRS parameter overrides, deck-based card filtering queries, and batch review processing for multi-card review sessions.

## MODIFIED Requirements

### Requirement: Per-Deck FSRS Parameters (was: Global parameters only)
The system SHALL allow per-deck FSRS-5 parameter overrides via an optional `fsrs_params` TEXT column on the `decks` table. When set, cards in that deck SHALL use deck-specific w-parameters and desiredRetention. When null, global defaults SHALL be used. The `FsrsScheduler` SHALL accept an optional `params: FsrsParams?` parameter.

#### Scenario: Deck uses custom parameters
- **WHEN** a deck has custom fsrs_params set with desiredRetention=0.90 and cards from that deck are reviewed
- **THEN** the FSRS-5 scheduler uses the deck's w-parameters and 0.90 retention instead of the global defaults

#### Scenario: Deck uses global defaults
- **WHEN** a deck has null fsrs_params
- **THEN** cards from that deck use FsrsParams.DEFAULT (w-array with desiredRetention=0.85)

#### Scenario: Invalid parameters rejected
- **WHEN** invalid FSRS params are written (wrong array size or retention outside 0.5-0.99)
- **THEN** the write is rejected with a validation error

### Requirement: Deck-Based Card Filtering (was: Global due query only)
The system SHALL add `FsrsCardsDao.getDueByEntityIds(entityIds: List<String>, limit: Int, offset: Int)` to return due cards filtered to specific entity IDs. This method SHALL support pagination.

#### Scenario: Querying due cards for a deck
- **WHEN** a deck's filtered moves are ["move1", "move2", "move3"] and only move2 has a due card
- **THEN** getDueByEntityIds returns only the due card for move2

#### Scenario: Paginated due query
- **WHEN** a deck has 45 due cards and limit=20, offset=0
- **THEN** only the first 20 due cards are returned

### Requirement: Batch Review Processing (was: Single card only)
The system SHALL add `processReviews(entries: List<ReviewEntry>)` to process multiple reviews in a single SQLDelight transaction. The operation SHALL be all-or-nothing. Each entry SHALL contain cardId + rating + timestamp. The method SHALL return `List<ReviewResult>`.

#### Scenario: Processing 5 reviews in batch
- **WHEN** `processReviews` is called with 5 ReviewEntries
- **THEN** all 5 fsrs_cards rows are updated, 5 reviews are inserted, 5 provenance events are appended, and the operation completes in a single transaction

#### Scenario: Batch failure rolls back
- **WHEN** one of 5 reviews in a batch fails (e.g., invalid cardId)
- **THEN** no changes are committed — all 5 updates, inserts, and provenance events are rolled back

## State (Delta Types)
```kotlin
data class FsrsParams(
    val w: List<Double>,            // 19-element array
    val desiredRetention: Double    // default 0.85
) {
    companion object {
        val DEFAULT = FsrsParams(
            w = listOf(0.4, 0.6, 2.4, 5.8, 4.93, 0.94, 0.86, 0.01, 1.49, 0.14,
                       0.94, 2.18, 0.05, 0.34, 1.26, 0.29, 2.61, 0.73, 0.01),
            desiredRetention = 0.85
        )
    }
}

data class ReviewEntry(
    val cardId: String,
    val rating: Rating,
    val reviewedAt: Long
)

data class ReviewResult(
    val cardId: String,
    val newStability: Double,
    val newDifficulty: Double,
    val newDue: Long,
    val newState: CardState
)
```

## Data Flow
1. Deck training data view: `FsrsCardsDao.getDueByEntityIds(ids, limit, offset)` returns paginated due cards for a specific deck
2. Before processing: resolve deck's FSRS params via `DecksDao.getDeckParams(deckId)` — if null, use `FsrsParams.DEFAULT`
3. `processReviews()` opens single transaction: for each entry, compute FSRS with resolved params → update fsrs_cards → insert review → append provenance event → all or nothing
4. Per-deck params managed through DeckDetailScreen or Settings; serialized as JSON in `decks.fsrs_params` column; validated on write (must be 19-element w-array + retention between 0.5 and 0.99)
