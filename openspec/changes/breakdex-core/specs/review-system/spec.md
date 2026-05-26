## ADDED Requirements

### Requirement: Review session flow
The review screen SHALL display a 3-step flow: (1) Start screen showing due card count and a "Start Session" button, (2) Active review showing move/combo name, video placeholder, and assessment button, (3) Rating selection with 4 buttons (Again/Hard/Good/Easy) after assessment. After all due cards are reviewed, a completion screen SHALL display with a summary message.

#### Scenario: Empty due queue shows start screen
- **WHEN** there are no due cards
- **THEN** the review screen SHALL show "No cards due" with a count of 0

#### Scenario: Full review cycle completes
- **WHEN** user starts a session with 3 due cards and reviews all 3
- **THEN** the completion screen SHALL appear with "Great work!" message

### Requirement: 4-button rating
Each review SHALL present 4 rating buttons: Again (red, resets progress), Hard (amber, smaller interval increase), Good (green, standard interval), Easy (teal, largest interval increase). Button colors SHALL match the design system's `ratingColor()` mapping. Pressing a rating SHALL call `processReview()` on the repository and advance to the next card.

#### Scenario: Rating persists correctly
- **WHEN** user rates a card as "Hard"
- **THEN** the repository SHALL store the review with rating "HARD" and the FSRS scheduler SHALL compute the corresponding interval adjustment

### Requirement: Due card filtering
The system SHALL query due cards by comparing `fsrs_cards.due` timestamp against the current time. Only cards with `due <= now` SHALL appear in the review queue. Cards in NEW state with no review history SHALL also appear due.

#### Scenario: Future-due cards are excluded
- **WHEN** a card has due timestamp in the future
- **THEN** it SHALL NOT appear in the due card query
