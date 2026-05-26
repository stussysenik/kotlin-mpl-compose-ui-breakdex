package com.breakdex.domain.fsrs

import com.breakdex.domain.model.*
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Pure Kotlin port of the FSRS-5 algorithm.
 *
 * Models human memory with two variables:
 * - Stability (S): days until retrievability drops to desired retention
 * - Difficulty (D): 0-10 scale of inherent item difficulty
 *
 * Forgetting curve: R(t) = (1 + t/(9*S))^(-1)
 * where t = elapsed days, S = stability
 *
 * Retention target 0.85 (not 0.90) because motor skills decay slower
 * than academic knowledge. Fewer reviews, less fatigue.
 */
class FsrsScheduler(
    val desiredRetention: Double = 0.85,
    private val learningSteps: List<Double> = listOf(10.0 / 1440.0),
    private val relearningSteps: List<Double> = listOf(10.0 / 1440.0),
    private val maximumInterval: Int = 36500,
    private val enableFuzzing: Boolean = true
) {
    private val decay = -0.5
    private val factor = 19.0 / 81.0
    private val w = doubleArrayOf(
        0.5701, 1.4436, 4.1384, 10.9355, 5.1443,
        1.2006, 0.8627, 0.0362, 1.629, 0.1342,
        1.0166, 2.4385, 1.1828
    )

    fun config() = FsrsConfig(
        desiredRetention = desiredRetention,
        learningSteps = learningSteps,
        relearningSteps = relearningSteps,
        maximumInterval = maximumInterval,
        enableFuzzing = enableFuzzing
    )

    fun reviewCard(
        card: FsrsCard,
        rating: ReviewRating,
        reviewTime: Instant = Clock.System.now()
    ): FsrsReviewResult {
        val fsrsRating = FsrsRating.fromReviewRating(rating)
        val state = FsrsState.fromValue(card.fsrsState)
        val elapsedDays = card.lastReview?.let { last ->
            (reviewTime.toEpochMilliseconds() - last.toEpochMilliseconds())
                .toDouble() / (24.0 * 60.0 * 60.0 * 1000.0)
        } ?: 0.0

        val newState: FsrsState
        val newDue: Instant
        val newStability: Double
        val newDifficulty: Double

        when (fsrsRating) {
            FsrsRating.AGAIN -> {
                newState = if (state == FsrsState.REVIEW) FsrsState.RELEARNING else state
                newStability = computeStabilityAfterLapse(
                    card.stability, card.difficulty, 0.0
                )
                newDifficulty = minOf(10.0, maxOf(1.0, card.difficulty + w[4]))
                val stepDays = relearningSteps.firstOrNull() ?: (10.0 / 1440.0)
                newDue = reviewTime.plus(
                    (stepDays * 24 * 60 * 60 * 1000).roundToLong(),
                    kotlinx.datetime.DateTimeUnit.MILLISECOND
                )
            }
            else -> {
                val retrievability = if (elapsedDays > 0 && card.stability > 0) {
                    (1.0 + elapsedDays / (9.0 * card.stability)).pow(-1.0)
                } else 1.0

                newStability = computeStability(
                    card.difficulty, card.stability, retrievability, fsrsRating
                )
                newDifficulty = minOf(10.0, maxOf(1.0,
                    card.difficulty +
                    w[4] * (fsrsRating.value - 3.0) +
                    w[5] * (card.difficulty - 3.0)
                ))

                newState = when (state) {
                    FsrsState.NEW, FsrsState.LEARNING -> {
                        val steps = if (state == FsrsState.LEARNING) learningSteps else learningSteps
                        val stepIndex = card.reps.coerceIn(0, steps.size - 1)
                        if (stepIndex >= steps.size - 1) FsrsState.REVIEW
                        else FsrsState.LEARNING
                    }
                    FsrsState.RELEARNING -> {
                        val stepIndex = card.reps.coerceIn(0, relearningSteps.size - 1)
                        if (stepIndex >= relearningSteps.size - 1) FsrsState.REVIEW
                        else FsrsState.RELEARNING
                    }
                    FsrsState.REVIEW -> FsrsState.REVIEW
                }

                val intervalDays = computeInterval(newStability)
                val fuzzed = if (enableFuzzing) fuzz(intervalDays) else intervalDays
                val cappedInterval = minOf(fuzzed, maximumInterval.toDouble())
                newDue = reviewTime.plus(
                    (cappedInterval * 24 * 60 * 60 * 1000).roundToLong(),
                    kotlinx.datetime.DateTimeUnit.MILLISECOND
                )
            }
        }

        return FsrsReviewResult(
            dueDate = newDue,
            preState = state.value,
            postState = newState.value,
            stability = newStability,
            difficulty = newDifficulty
        )
    }

    fun getRetrievability(card: FsrsCard, now: Instant = Clock.System.now()): Double {
        if (card.lastReview == null || card.stability <= 0) return 0.0
        val elapsedDays = (now.toEpochMilliseconds() - card.lastReview!!.toEpochMilliseconds())
            .toDouble() / (24.0 * 60.0 * 60.0 * 1000.0)
        return (1.0 + elapsedDays / (9.0 * card.stability)).pow(-1.0)
    }

    fun previewIntervals(
        card: FsrsCard,
        now: Instant = Clock.System.now()
    ): Map<ReviewRating, Double> = ReviewRating.entries.associateWith { rating ->
        val result = reviewCard(card, rating, now)
        (result.dueDate.toEpochMilliseconds() - now.toEpochMilliseconds())
            .toDouble() / (24.0 * 60.0 * 60.0 * 1000.0)
    }

    fun initCard(entityId: String, entityType: String = "move"): FsrsCard {
        val now = Clock.System.now()
        val stepDays = learningSteps.firstOrNull() ?: (10.0 / 1440.0)
        val due = now.plus(
            (stepDays * 24 * 60 * 60 * 1000).roundToLong(),
            kotlinx.datetime.DateTimeUnit.MILLISECOND
        )
        return FsrsCard(
            entityId = entityId,
            entityType = entityType,
            stability = 0.0,
            difficulty = 0.0,
            due = due,
            fsrsState = 0
        )
    }

    private fun computeStability(
        difficulty: Double,
        stability: Double,
        retrievability: Double,
        rating: FsrsRating
    ): Double {
        val hardPenalty = if (rating == FsrsRating.HARD) w[6] else 1.0
        val easyBonus = if (rating == FsrsRating.EASY) w[7] else 1.0

        return stability * (1.0 +
            factor *
            hardPenalty *
            (11.0 - difficulty).pow(decay) *
            easyBonus *
            (stability.pow(decay) - 1.0)
        )
    }

    private fun computeStabilityAfterLapse(
        stability: Double,
        difficulty: Double,
        retrievability: Double
    ): Double {
        return w[8] *
            (11.0 - difficulty).pow(decay) *
            (stability.pow(decay) - 1.0) *
            (1.0 - w[9] * (1.0 - retrievability))
    }

    private fun computeInterval(stability: Double): Double {
        return (stability / factor) *
            (desiredRetention.pow(1.0 / decay) - 1.0)
    }

    private fun fuzz(interval: Double): Double {
        val generator = Random(System.currentTimeMillis().toInt())
        return interval * (0.95 + generator.nextDouble() * 0.10)
    }
}
