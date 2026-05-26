package com.breakdex.domain.model

import kotlin.math.pow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.math.roundToInt

sealed interface ReviewableItem {
    val entityId: String
    val entityType: String
    val displayName: String
    val category: String?
    val videoPath: String?
}

data class ReviewableMove(val move: Move) : ReviewableItem {
    override val entityId get() = move.id
    override val entityType get() = "move"
    override val displayName get() = move.name
    override val category get() = move.category
    override val videoPath get() = move.videoPath
}

data class ReviewableCombo(val combo: Combo) : ReviewableItem {
    override val entityId get() = combo.id
    override val entityType get() = "combo"
    override val displayName get() = combo.name
    override val category get() = null
    override val videoPath get() = combo.activeVideoPath
}

data class ReviewableItemWithCard(
    val item: ReviewableItem,
    val card: FsrsCard?
) {
    val retrievability: Double
        get() {
            val c = card ?: return 0.0
            if (c.lastReview == null || c.stability <= 0) return 0.0
            val elapsedDays = Clock.System.now().toEpochMilliseconds()
                .minus(c.lastReview!!.toEpochMilliseconds())
                .toDouble() / (1440.0 * 60_000.0)
            return (1.0 + elapsedDays / (9.0 * c.stability)).pow(-1.0)
        }

    val stateLabel: String
        get() = when (card?.fsrsState) {
            0 -> "New"
            1 -> "Learning"
            2 -> "Review"
            3 -> "Relearning"
            else -> "New"
        }

    val dueDate: Instant
        get() = card?.due ?: Clock.System.now()

    val learningState: LearningState
        get() = LearningState.fromFsrsState(card?.fsrsState ?: 0)
}

data class SrsCoefficients(
    val stability: Double,
    val difficulty: Double,
    val retrievability: Double,
    val intervalDays: Double,
    val reps: Int,
    val lapses: Int,
    val fsrsState: Int
) {
    val stateLabel: String
        get() = when (fsrsState) {
            0 -> "New"
            1 -> "Learning"
            2 -> "Review"
            3 -> "Relearning"
            else -> "New"
        }

    val stabilityFormatted: String
        get() = when {
            stability < 1.0 -> "${(stability * 24).toInt()}h"
            stability < 30.0 -> "${stability.toInt()}d"
            else -> "${(stability / 3.0).roundToInt() / 10.0}mo"
        }
}

data class DueSummary(
    val newDue: Int,
    val learningDue: Int,
    val reviewDue: Int,
    val totalDueToday: Int,
    val dueTomorrow: Int
) {
    val totalDueNow get() = newDue + learningDue + reviewDue
}

data class TotalStateCounts(
    val newCount: Int,
    val learningCount: Int,
    val reviewCount: Int,
    val relearningCount: Int
) {
    val total get() = newCount + learningCount + reviewCount + relearningCount
}

data class CategoryMastery(
    val category: String,
    val totalCards: Int,
    val newCount: Int,
    val learningCount: Int,
    val reviewCount: Int,
    val relearningCount: Int,
    val dueCount: Int
) {
    val masteryPercent: Double
        get() = if (totalCards > 0) reviewCount.toDouble() / totalCards else 0.0
}

data class FsrsReviewResult(
    val dueDate: Instant,
    val preState: Int,
    val postState: Int,
    val stability: Double,
    val difficulty: Double
) {
    val isGraduation: Boolean get() = preState != 2 && postState == 2
}

data class FsrsConfig(
    val desiredRetention: Double = 0.85,
    val learningSteps: List<Double> = listOf(10.0 / 1440.0),
    val relearningSteps: List<Double> = listOf(10.0 / 1440.0),
    val maximumInterval: Int = 36500,
    val enableFuzzing: Boolean = true
)

enum class FsrsRating(val value: Int) {
    AGAIN(1), HARD(2), GOOD(3), EASY(4);

    companion object {
        fun fromReviewRating(rating: ReviewRating): FsrsRating = when (rating) {
            ReviewRating.AGAIN -> AGAIN
            ReviewRating.HARD -> HARD
            ReviewRating.GOOD -> GOOD
            ReviewRating.EASY -> EASY
        }
    }
}

data class ReviewCardDisplaySettings(
    val showTitle: Boolean = true,
    val showState: Boolean = true,
    val showCategory: Boolean = true,
    val showComboTimeline: Boolean = false,
    val playRate: Float = 1.0f,
    val loopEnabled: Boolean = false,
    val showDifficulty: Boolean = true,
    val showRetrievability: Boolean = false
)

data class SyncProgress(
    val totalOperations: Int,
    val completedOperations: Int,
    val failedOperations: Int,
    val currentOperation: String? = null,
    val isSyncing: Boolean = false,
    val etaSeconds: Int? = null,
    val lastSyncTimestamp: Instant? = null
) {
    val progress: Float
        get() = if (totalOperations > 0) completedOperations.toFloat() / totalOperations else 0f

    val isComplete: Boolean
        get() = totalOperations > 0 && completedOperations + failedOperations >= totalOperations

    val pendingOperations: Int
        get() = totalOperations - completedOperations - failedOperations
}

data class ComboStats(
    val moveCount: Int,
    val averageRating: Double? = null,
    val totalReviews: Int = 0,
    val lastReviewed: Instant? = null,
    val masteryLevel: Float = 0f,
    val totalMoves: Int = 0
) {
    val reviewEfficiency: Float
        get() = if (totalMoves > 0 && averageRating != null) 
            (averageRating.toFloat() / totalMoves) else 0f
}

data class ProvenanceReport(
    val totalEvents: Int,
    val earliestEvent: Instant? = null,
    val latestEvent: Instant? = null,
    val eventTypeCounts: Map<String, Int> = emptyMap(),
    val entityTypeCounts: Map<String, Int> = emptyMap(),
    val storageSizeBytes: Long = 0
)
