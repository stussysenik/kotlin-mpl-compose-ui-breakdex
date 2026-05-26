## ADDED Requirements

### Requirement: Pure Kotlin FSRS-5 implementation
The system SHALL implement the FSRS-5 spaced repetition algorithm entirely in Kotlin without native dependencies. The implementation SHALL include: forgetting curve `R(t) = (1 + t/(9*S))^(-1)`, stability computation after each rating, difficulty computation, interval fuzzing, and the full w-parameter matrix (19 parameters). Desired retention SHALL default to 0.85 for motor skill optimization.

#### Scenario: Card review computes new stability
- **WHEN** a card with known stability and difficulty is reviewed with rating GOOD
- **THEN** the scheduler SHALL return updated stability, difficulty, due date, and state

### Requirement: Learning steps
The scheduler SHALL support configurable learning steps defaulting to 10 minutes for initial learning. Cards in LEARNING state SHALL advance through learning steps before graduating to REVIEW state. The scheduler SHALL track reps, lapses, and state transitions (NEW -> LEARNING -> REVIEW -> RELEARNING).

#### Scenario: New card goes through learning steps
- **WHEN** a new card is reviewed for the first time with rating GOOD
- **THEN** the card SHALL enter LEARNING state with a 10-minute interval

### Requirement: Retrievability query
The scheduler SHALL provide `getRetrievability(card, now)` to compute current memory retrievability for any card at any point in time using the forgetting curve. This SHALL be used by the UI to display memory strength indicators.

#### Scenario: Retrievability decreases over time
- **WHEN** `getRetrievability` is called for a card with increasing elapsed time
- **THEN** the returned retrievability SHALL monotonically decrease from 1.0 toward 0.0

### Requirement: Interval preview
The scheduler SHALL provide `previewIntervals(card, rating)` to compute the next interval for each possible rating without mutating card state. This SHALL be used for showing preview intervals in the UI.

#### Scenario: Preview returns expected intervals
- **WHEN** `previewIntervals` is called for a card with rating GOOD
- **THEN** the returned interval SHALL match the interval that `reviewCard` would produce
