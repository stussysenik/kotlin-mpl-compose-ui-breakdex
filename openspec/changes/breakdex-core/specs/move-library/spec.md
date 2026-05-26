## ADDED Requirements

### Requirement: Move CRUD
The system SHALL support creating, reading, updating, and deleting breakdance moves. Each move SHALL have: id (UUID), name (required), category (optional), learningState (NEW/LEARNING/MASTERY), videoPath (optional), notes (optional), moveCount (1-8 star rating). The Add screen SHALL validate that name is non-empty before saving.

#### Scenario: Move is created successfully
- **WHEN** user fills name and category on Add screen and taps save
- **THEN** a new move SHALL be persisted to the database and appear in the Arsenal list

#### Scenario: Empty name is rejected
- **WHEN** user taps save with an empty name field
- **THEN** an error indicator SHALL show and no move SHALL be created

### Requirement: Move categories
Categories SHALL be free-form text assigned per move. The Add screen SHALL provide a dropdown of existing categories from the database for quick selection. The Arsenal list SHALL show moves organized by category.

#### Scenario: Category dropdown shows existing categories
- **WHEN** user focuses the category field on Add screen
- **THEN** a dropdown SHALL show all unique categories from existing moves

### Requirement: Star rating
Each move SHALL have a `moveCount` field (1-8) representing the number of repetitions in a set, displayed as star icons. The Add screen SHALL provide a tappable star row for setting the count. The MoveDetail screen SHALL display the count as filled/unfilled stars.

#### Scenario: Star rating is selectable
- **WHEN** user taps the 5th star in the Add screen rating row
- **THEN** 5 stars SHALL be filled and moveCount SHALL be set to 5
