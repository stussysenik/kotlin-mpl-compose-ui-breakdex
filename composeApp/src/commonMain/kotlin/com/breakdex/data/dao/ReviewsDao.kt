package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.Review
import com.breakdex.domain.model.ReviewRating
import com.breakdex.domain.model.ReviewType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class ReviewsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getRecent(limit: Int = 50): Flow<List<Review>> =
        q.getRecentReviews(limit.toLong()).asFlow().mapToList(io).map { list ->
            list.map { it.toReview() }
        }

    fun getByEntity(entityId: String): Flow<List<Review>> =
        q.getReviewsByEntity(entityId, entityId).asFlow().mapToList(io).map { list ->
            list.map { it.toReview() }
        }

    suspend fun getStats(): ReviewStatsData = withContext(io) {
        val row = q.getReviewStats().executeAsOne()
        ReviewStatsData(
            row.total,
            row.again_count ?: 0L,
            row.hard_count ?: 0L,
            row.good_count ?: 0L,
            row.easy_count ?: 0L
        )
    }

    suspend fun insert(review: Review) = withContext(io) {
        q.insertReview(
            review.id, review.rating.dbValue, review.reviewType.dbValue,
            review.moveId, review.comboId, review.entityIdSnapshot, review.entityType,
            review.entityDisplayName, review.entityCategory,
            review.fsrsPreState?.toLong(), review.fsrsPostState?.toLong(),
            review.createdAt.toEpochMilliseconds()
        )
    }

    suspend fun countSince(timestampMillis: Long): Long = withContext(io) {
        q.countReviewsSince(timestampMillis).executeAsOne()
    }

    fun getReviewStreak(): Flow<List<Long>> =
        q.getReviewStreak().asFlow().mapToList(io)

    private fun com.breakdex.db.Reviews.toReview() = Review(
        id = id, rating = ReviewRating.fromString(rating),
        reviewType = ReviewType.fromString(review_type),
        moveId = move_id, comboId = combo_id,
        entityIdSnapshot = entity_id_snapshot, entityType = entity_type,
        entityDisplayName = entity_display_name, entityCategory = entity_category,
        fsrsPreState = fsrs_pre_state?.toInt(), fsrsPostState = fsrs_post_state?.toInt(),
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}

data class ReviewStatsData(
    val total: Long,
    val againCount: Long,
    val hardCount: Long,
    val goodCount: Long,
    val easyCount: Long
)
