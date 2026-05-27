## ADDED: E2E Testing

Maestro E2E test flows that validate core Breakdex functionality on iOS simulator. Each flow is a self-contained journey through a user-facing feature.

### Home Screen Flow

**File**: `.maestro/flows/home_screen.yaml`

Verifies that the Arsenal tab renders with:
- "Arsenal" heading
- Due review card (when cards exist)  
- Category chips
- Recent moves list
- Empty state (when no moves)
- Bottom navigation bar with 4 tabs

### Add Move Flow

**File**: `.maestro/flows/add_move.yaml`

Verifies the move creation workflow:
- Navigate to Add tab
- Fill move name, category, count
- Save move
- Verify it appears on Home screen

### Review Session Flow

**File**: `.maestro/flows/review_session.yaml`

Verifies the spaced-repetition drill:
- Navigate to Drill tab
- Start review session
- Rate a card (Again/Hard/Good/Easy)
- Verify session completion or next card

### Combo Flow

**File**: `.maestro/flows/combo_flow.yaml`

Verifies combo creation from existing moves:
- Navigate through Home → Combos
- Select moves for combo
- Verify combo detail with step timeline

### Constraints

- Must pass against a clean (no seed data) install
- Must pass against a simulator with at least one move seeded
- Each flow must be idempotent (can re-run without prior cleanup)
- All flows execute via `maestro test .maestro/flows/`
