package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.FsrsCard
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.Move
import com.breakdex.domain.model.ReviewableItemWithCard
import com.breakdex.domain.model.ReviewableMove
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

class FsrsCardsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getById(entityId: String, entityType: String = "move"): Flow<FsrsCard?> =
        q.getFsrsCard(entityId, entityType).asFlow().mapToOneOrNull(io).map { it?.toFsrsCard() }

    fun getDueCards(): Flow<List<FsrsCardWithMoveView>> =
        q.getDueCards(Clock.System.now().toEpochMilliseconds())
            .asFlow().mapToList(io).map { list ->
                list.map { FsrsCardWithMoveView(it.toFsrsCard(), it.toMoveOrNull()) }
            }

    fun getDueCardsByCategory(category: String): Flow<List<FsrsCardWithMoveView>> =
        q.getDueCardsByCategory(Clock.System.now().toEpochMilliseconds(), category)
            .asFlow().mapToList(io).map { list ->
                list.map { FsrsCardWithMoveView(it.toFsrsCard(), it.toMoveOrNull()) }
            }

    fun getByState(state: Int): Flow<List<FsrsCardWithMoveView>> =
        q.getCardsByState(state.toLong())
            .asFlow().mapToList(io).map { list ->
                list.map { FsrsCardWithMoveView(it.toFsrsCard(), it.toMoveOrNull()) }
            }

    suspend fun getAllDueCardsSnapshot(): List<FsrsCardWithMoveView> = withContext(io) {
        q.getDueCards(Clock.System.now().toEpochMilliseconds()).executeAsList()
            .map { FsrsCardWithMoveView(it.toFsrsCard(), it.toMoveOrNull()) }
    }

    suspend fun upsert(card: FsrsCard) = withContext(io) {
        q.upsertFsrsCard(
            card.entityId, card.entityType, card.stability, card.difficulty,
            card.due.toEpochMilliseconds(), card.lastReview?.toEpochMilliseconds(),
            card.reps.toLong(), card.lapses.toLong(), card.fsrsState.toLong()
        )
    }

    suspend fun findOrCreate(entityId: String, entityType: String = "move", factory: (String, String) -> FsrsCard): FsrsCard = withContext(io) {
        val existing = q.getFsrsCard(entityId, entityType).executeAsOneOrNull()
        if (existing != null) existing.toFsrsCard()
        else {
            val card = factory(entityId, entityType)
            upsert(card)
            card
        }
    }

    private fun com.breakdex.db.Fsrs_cards.toFsrsCard() = FsrsCard(
        entityId = entity_id, entityType = entity_type,
        stability = stability, difficulty = difficulty,
        due = Instant.fromEpochMilliseconds(due),
        lastReview = last_review?.let { Instant.fromEpochMilliseconds(it) },
        reps = reps.toInt(), lapses = lapses.toInt(), fsrsState = fsrs_state.toInt()
    )

    private fun com.breakdex.db.GetDueCards.toFsrsCard() = FsrsCard(
        entityId = entity_id, entityType = entity_type,
        stability = stability, difficulty = difficulty,
        due = Instant.fromEpochMilliseconds(due),
        lastReview = last_review?.let { Instant.fromEpochMilliseconds(it) },
        reps = reps.toInt(), lapses = lapses.toInt(), fsrsState = fsrs_state.toInt()
    )

    private fun com.breakdex.db.GetCardsByState.toFsrsCard() = FsrsCard(
        entityId = entity_id, entityType = entity_type,
        stability = stability, difficulty = difficulty,
        due = Instant.fromEpochMilliseconds(due),
        lastReview = last_review?.let { Instant.fromEpochMilliseconds(it) },
        reps = reps.toInt(), lapses = lapses.toInt(), fsrsState = fsrs_state.toInt()
    )

    private fun com.breakdex.db.GetDueCards.toMoveOrNull(): Move? {
        if (entity_type != "move" || move_id_fk == null) return null
        return Move(
            id = move_id_fk, name = move_name ?: "Unknown",
            learningState = LearningState.fromString(learning_state ?: "NEW"),
            category = category ?: "default", videoPath = video_path,
            originalVideoName = original_video_name
        )
    }

    private fun com.breakdex.db.GetDueCardsByCategory.toFsrsCard() = FsrsCard(
        entityId = entity_id, entityType = entity_type,
        stability = stability, difficulty = difficulty,
        due = Instant.fromEpochMilliseconds(due),
        lastReview = last_review?.let { Instant.fromEpochMilliseconds(it) },
        reps = reps.toInt(), lapses = lapses.toInt(), fsrsState = fsrs_state.toInt()
    )

    private fun com.breakdex.db.GetDueCardsByCategory.toMoveOrNull(): Move? {
        if (entity_type != "move" || move_id_fk == null) return null
        return Move(
            id = move_id_fk, name = move_name ?: "Unknown",
            learningState = LearningState.fromString(learning_state ?: "NEW"),
            category = category ?: "default", videoPath = video_path,
            originalVideoName = original_video_name
        )
    }

    private fun com.breakdex.db.GetCardsByState.toMoveOrNull(): Move? {
        if (entity_type != "move" || move_id_fk == null) return null
        return Move(
            id = move_id_fk, name = move_name ?: "Unknown",
            learningState = LearningState.fromString(learning_state ?: "NEW"),
            category = category ?: "default", videoPath = video_path,
            originalVideoName = original_video_name
        )
    }

    data class FsrsCardWithMoveView(val card: FsrsCard, val move: Move?) {
        val toReviewableItem: ReviewableItemWithCard
            get() {
                val item = if (move != null) ReviewableMove(move)
                else ReviewableMove(Move(id = card.entityId, name = "Unknown"))
                return ReviewableItemWithCard(item, card)
            }
    }
}
