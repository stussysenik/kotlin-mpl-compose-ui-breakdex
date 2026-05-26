package com.breakdex.domain.model

data class StatsSnapshot(
    val totalMoves: Int = 0,
    val totalReviews: Int = 0,
    val dueCards: Int = 0,
    val masteryCount: Int = 0,
    val learningCount: Int = 0,
    val newCount: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val reviewedToday: Int = 0,
    val reviewedThisWeek: Int = 0,
    val lastReviewTimestamp: kotlinx.datetime.Instant? = null
)

data class LabKanbanState(
    val ideaMoves: List<String> = emptyList(),
    val attemptingMoves: List<String> = emptyList(),
    val landedMoves: List<String> = emptyList(),
    val cleanMoves: List<String> = emptyList()
)

data class FlowGraphNode(
    val moveId: String,
    val moveName: String,
    val learningState: String,
    val category: String,
    val affinity: String? = null,
    val edgeCount: Int = 0
)

data class FlowGraphData(
    val nodes: List<FlowGraphNode> = emptyList(),
    val links: List<AuraLink> = emptyList(),
    val centerMoveId: String? = null
)

data class DeckReviewSession(
    val deckId: String,
    val deckName: String,
    val totalMoves: Int,
    val completedMoves: Int,
    val isActive: Boolean = false
)

data class BattleConfig(
    val difficulty: BattleDifficulty = BattleDifficulty.MEDIUM,
    val totalMoves: Int = 20,
    val durationSeconds: Int = 120,
    val showNames: Boolean = true,
    val showCategory: Boolean = false
)

data class PartyConfig(
    val sourceDeckIds: List<String> = emptyList(),
    val sourceSetIds: List<String> = emptyList(),
    val cycleDurationMs: Long = 3000L,
    val includeMoves: Boolean = true,
    val includeCombos: Boolean = false
)
