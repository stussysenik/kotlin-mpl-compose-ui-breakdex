# Flow Graph

## Purpose
Interactive move-to-move transition graph rendered on a Canvas, showing AuraLinks (affinity relationships) between moves. Enables exploration of move relationships, focus-mode ego networks, and cluster-based set creation.

## ADDED Requirements

### Requirement: Canvas-Rendered Graph
The system SHALL render a graph on Compose Canvas with nodes (moves) and edges (AuraLinks) using force-directed layout simulation. Nodes SHALL display as labeled circles and edges SHALL display as bezier curves styled by affinity type.

#### Scenario: Graph renders with AuraLinks
- **WHEN** FlowGraphScreen opens with 50 moves and 200 AuraLinks
- **THEN** a force-directed layout runs on a background coroutine, and nodes and edges render on the Canvas with positions updating at 30fps

### Requirement: AuraLink Affinity Types
The system SHALL support three AuraLink affinity types: NATURAL (green, thick stroke), POSSIBLE (blue, dashed), and STRETCH (purple, dotted). Edge rendering SHALL vary by affinity type.

#### Scenario: Viewing different edge types
- **WHEN** a move has NATURAL links to 3 other moves and POSSIBLE links to 2
- **THEN** edges to the 3 natural-neighbor nodes render as thick green bezier curves and edges to the 2 possible-neighbor nodes render as dashed blue bezier curves

### Requirement: Focus Mode
The system SHALL support tap-to-focus mode showing an ego network (1-hop neighbors only). Non-neighbor nodes SHALL fade to 0.2 alpha. Edges SHALL be filtered to only connected links.

#### Scenario: Focusing on a node
- **WHEN** user taps a node with 5 neighbors in a 50-node graph
- **THEN** only the tapped node and its 5 neighbors remain at full opacity, all other nodes fade to 0.2 alpha, and only edges connected to the focused node are shown

### Requirement: Cluster Inspection
The system SHALL auto-detect connected components and display a floating count badge near each cluster centroid. Tapping a cluster SHALL highlight it.

#### Scenario: Viewing clusters
- **WHEN** the graph contains 3 disconnected subgraphs (connected components)
- **THEN** a cluster badge showing the node count appears near each cluster's centroid

### Requirement: Aura Presets
The system SHALL support loading predefined link sets from the `aura_presets` table via a dropdown selector. Selecting a preset SHALL replace the active links and trigger a re-layout.

#### Scenario: Loading a preset
- **WHEN** user selects "Natural Transitions" preset from the dropdown
- **THEN** the graph's edges are replaced with the preset's link set and the force-directed layout repositions all nodes

### Requirement: Multi-Select Set Creation
The system SHALL support long-press-selection mode for multi-selecting move nodes. A "Create Set" button in a bottom bar SHALL save selected nodes to the `sets` table.

#### Scenario: Creating a set from selected nodes
- **WHEN** user long-presses to enter selection mode, selects 3 nodes, and taps "Create Set"
- **THEN** a new Set is created with 3 SetItems in the sets table

### Requirement: Pan and Zoom
The system SHALL support drag-to-pan with physics-based inertia on release and pinch-to-zoom. A fit-to-screen button SHALL reset the viewport.

#### Scenario: Panning with inertia
- **WHEN** user drags the graph and releases
- **THEN** the viewport continues to drift with decelerating velocity (inertia) before settling

## State
```kotlin
data class FlowGraphState(
    val nodes: List<FlowNode>,
    val edges: List<FlowEdge>,
    val focusNodeId: String?,
    val selectedNodeIds: Set<String>,
    val clusterHighlights: Set<String>,
    val activePreset: AuraPreset?,
    val layout: GraphLayout,
    val scale: Float,
    val offset: Offset
)

data class FlowNode(
    val moveId: String,
    val label: String,
    val category: String?,
    val x: Float,
    val y: Float
)

data class FlowEdge(
    val fromMoveId: String,
    val toMoveId: String,
    val affinity: AuraAffinity   // NATURAL, POSSIBLE, STRETCH
)

data class AuraLink(
    val fromMoveId: String,
    val toMoveId: String,
    val affinity: AuraAffinity,
    val createdAt: Long
)

data class AuraPreset(
    val id: String,
    val name: String,
    val isDefault: Boolean,
    val links: List<AuraLink>
)

data class GraphLayout(
    val nodes: Map<String, Offset>,
    val velocity: Map<String, Offset>
)

enum class AuraAffinity { NATURAL, POSSIBLE, STRETCH }
```

## UI
```
FlowGraphScreen
├── GraphCanvas (Compose Canvas with drawScope)
│   ├── EdgeDrawer (bezier curves per affinity style)
│   ├── NodeDrawer (circles with move name label)
│   ├── FocusOverlay (dimmed background when focus mode active)
│   └── ClusterBadge (floating count badge near cluster centroid)
├── GraphToolbar
│   ├── FocusModeToggle
│   ├── PresetDropdown (load/save/delete presets)
│   ├── ZoomControls (+/-, fit-to-screen)
│   └── SelectionModeToggle
├── SelectionBottomBar (visible in multi-select mode)
│   ├── SelectedCount
│   └── CreateSetButton
└── NodeDetailSheet (slide-up on node tap in non-focus mode)
    ├── MoveInfo (name, category, state)
    ├── AffinityList (1-hop links with types)
    └── FocusButton ("Show connections")
```

## Data Flow
1. On screen entry, AuraDao loads all AuraLinks → positions computed via force-directed layout coroutine
2. User taps node → focusNodeId set → all non-1-hop nodes set to 0.2 alpha; edges filtered to only connected links
3. User long-press → selectedNodeIds toggled; "Create Set" writes new Set + SetItems via SetsDao
4. Preset load → active links replaced; graph re-layouts
5. Force-directed layout runs in background with target frame rate (30fps), emits updated positions to StateFlow
