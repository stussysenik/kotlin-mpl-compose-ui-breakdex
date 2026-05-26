package com.breakdex.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDb
import com.breakdex.domain.fsrs.FsrsScheduler
import com.breakdex.domain.model.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

class BreakdexRepository(
    private val db: BreakdexDb,
    private val scheduler: FsrsScheduler
) {
    private val queries = db.breakdexDbQueries
    private val ioDispatcher = Dispatchers.IO

    // ── Moves ──────────────────────────────────────────────────────────

    fun getAllMoves(): Flow<List<Move>> =
        queries.getAllMoves().asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toMove() }
        }

    fun getMoveById(id: String): Flow<Move?> =
        queries.getMoveById(id).asFlow().mapToOneOrNull(ioDispatcher).map { it?.toMove() }

    fun getMovesByCategory(category: String): Flow<List<Move>> =
        queries.getMovesByCategory(category).asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toMove() }
        }

    fun getAllCategories(): Flow<List<String>> =
        queries.getAllCategories().asFlow().mapToList(ioDispatcher)

    suspend fun insertMove(move: Move) = withContext(ioDispatcher) {
        queries.insertMove(
            id = move.id,
            name = move.name,
            learning_state = move.learningState.dbValue,
            category = move.category,
            video_path = move.videoPath,
            original_video_name = move.originalVideoName,
            notes = move.notes,
            image_paths = move.imagePaths,
            content_hash = move.contentHash,
            move_count = move.moveCount.toLong(),
            created_at = move.createdAt.toEpochMilliseconds()
        )
    }

    suspend fun updateMove(move: Move) = withContext(ioDispatcher) {
        queries.updateMove(
            name = move.name,
            learning_state = move.learningState.dbValue,
            category = move.category,
            video_path = move.videoPath,
            original_video_name = move.originalVideoName,
            notes = move.notes,
            image_paths = move.imagePaths,
            content_hash = move.contentHash,
            move_count = move.moveCount.toLong(),
            archived_at = move.archivedAt?.toEpochMilliseconds(),
            archive_reason = move.archiveReason,
            id = move.id
        )
    }

    suspend fun deleteMove(id: String) = withContext(ioDispatcher) {
        queries.deleteMove(id)
    }

    suspend fun countAllMoves(): Long = withContext(ioDispatcher) {
        queries.countAllMoves().executeAsOne()
    }

    // ── Combos ─────────────────────────────────────────────────────────

    fun getAllCombos(): Flow<List<Combo>> =
        queries.getAllCombos().asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toCombo() }
        }

    fun getComboById(id: String): Flow<Combo?> =
        queries.getComboById(id).asFlow().mapToOneOrNull(ioDispatcher).map { it?.toCombo() }

    fun getComboMoves(comboId: String): Flow<List<ComboMove>> =
        queries.getComboMoves(comboId).asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toComboMove() }
        }

    suspend fun insertCombo(combo: Combo) = withContext(ioDispatcher) {
        queries.insertCombo(
            id = combo.id,
            name = combo.name,
            notes = combo.notes,
            active_video_path = combo.activeVideoPath,
            content_hash = combo.contentHash,
            created_at = combo.createdAt.toEpochMilliseconds()
        )
    }

    suspend fun deleteCombo(id: String) = withContext(ioDispatcher) {
        queries.deleteComboMoves(id)
        queries.deleteCombo(id)
    }

    // ── FSRS Cards ─────────────────────────────────────────────────────

    fun getFsrsCard(entityId: String, entityType: String = "move"): Flow<FsrsCard?> =
        queries.getFsrsCard(entityId, entityType).asFlow().mapToOneOrNull(ioDispatcher)
            .map { it?.toFsrsCard() }

    fun getDueCards(): Flow<List<FsrsCardWithMove>> =
        queries.getDueCards(Clock.System.now().toEpochMilliseconds())
            .asFlow().mapToList(ioDispatcher).map { rows ->
                rows.map { FsrsCardWithMove(it.toFsrsCard(), it.toMoveOrNull()) }
            }

    fun getCardsByState(state: Int): Flow<List<FsrsCardWithMove>> =
        queries.getCardsByState(state.toLong())
            .asFlow().mapToList(ioDispatcher).map { rows ->
                rows.map { FsrsCardWithMove(it.toFsrsCard(), it.toMoveOrNull()) }
            }

    suspend fun upsertFsrsCard(card: FsrsCard) = withContext(ioDispatcher) {
        queries.upsertFsrsCard(
            entity_id = card.entityId,
            entity_type = card.entityType,
            stability = card.stability,
            difficulty = card.difficulty,
            due = card.due.toEpochMilliseconds(),
            last_review = card.lastReview?.toEpochMilliseconds(),
            reps = card.reps.toLong(),
            lapses = card.lapses.toLong(),
            fsrs_state = card.fsrsState.toLong()
        )
    }

    suspend fun ensureCard(entityId: String, entityType: String = "move"): FsrsCard =
        withContext(ioDispatcher) {
            val existing = queries.getFsrsCard(entityId, entityType).executeAsOneOrNull()
            if (existing != null) {
                existing.toFsrsCard()
            } else {
                val card = scheduler.initCard(entityId, entityType)
                upsertFsrsCard(card)
                card
            }
        }

    // ── Reviews ────────────────────────────────────────────────────────

    suspend fun insertReview(review: Review) = withContext(ioDispatcher) {
        queries.insertReview(
            id = review.id,
            rating = review.rating.dbValue,
            review_type = review.reviewType.dbValue,
            move_id = review.moveId,
            combo_id = review.comboId,
            entity_id_snapshot = review.entityIdSnapshot,
            entity_type = review.entityType,
            entity_display_name = review.entityDisplayName,
            entity_category = review.entityCategory,
            fsrs_pre_state = review.fsrsPreState?.toLong(),
            fsrs_post_state = review.fsrsPostState?.toLong(),
            created_at = review.createdAt.toEpochMilliseconds()
        )
    }

    fun getRecentReviews(limit: Int = 50): Flow<List<Review>> =
        queries.getRecentReviews(limit.toLong()).asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toReview() }
        }

    // ── Decks ──────────────────────────────────────────────────────────

    fun getAllDecks(): Flow<List<Deck>> =
        queries.getAllDecks().asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toDeck() }
        }

    suspend fun insertDeck(deck: Deck) = withContext(ioDispatcher) {
        queries.insertDeck(
            id = deck.id,
            name = deck.name,
            deck_type = deck.deckType,
            filter_criteria = deck.filterCriteria,
            session_size = deck.sessionSize.toLong(),
            created_at = deck.createdAt.toEpochMilliseconds()
        )
    }

    suspend fun deleteDeck(id: String) = withContext(ioDispatcher) {
        queries.deleteDeck(id)
    }

    fun getDeckMoves(deckId: String): Flow<List<Move>> =
        queries.getDeckMoves(deckId).asFlow().mapToList(ioDispatcher).map { rows ->
            rows.map { it.toMoveFromDeck() }
        }

    // ── FSRS Processing ────────────────────────────────────────────────

    suspend fun processReview(
        entityId: String,
        rating: ReviewRating,
        entityType: String = "move"
    ): FsrsReviewResult = withContext(ioDispatcher) {
        val card = ensureCard(entityId, entityType)
        val result = scheduler.reviewCard(card, rating)
        val newReps = if (rating != ReviewRating.AGAIN) card.reps + 1 else 0
        val newLapses = if (rating == ReviewRating.AGAIN && card.fsrsState == 2)
            card.lapses + 1 else card.lapses
        val updated = card.copy(
            stability = result.stability,
            difficulty = result.difficulty,
            due = result.dueDate,
            lastReview = Clock.System.now(),
            reps = newReps,
            lapses = newLapses,
            fsrsState = result.postState
        )
        upsertFsrsCard(updated)
        result
    }

    // ── Mapping extensions ─────────────────────────────────────────────

    private fun com.breakdex.db.GetAllMoves.toMove() = Move(
        id = id, name = name, learningState = LearningState.fromString(learning_state),
        category = category, videoPath = video_path, originalVideoName = original_video_name,
        notes = notes, imagePaths = image_paths, contentHash = content_hash,
        moveCount = move_count.toInt(), archivedAt = archived_at?.let { Instant.fromEpochMilliseconds(it) },
        archiveReason = archive_reason, createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.GetMoveById.toMove() = Move(
        id = id, name = name, learningState = LearningState.fromString(learning_state),
        category = category, videoPath = video_path, originalVideoName = original_video_name,
        notes = notes, imagePaths = image_paths, contentHash = content_hash,
        moveCount = move_count.toInt(), archivedAt = archived_at?.let { Instant.fromEpochMilliseconds(it) },
        archiveReason = archive_reason, createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.GetAllCombos.toCombo() = Combo(
        id = id, name = name, notes = notes,
        activeVideoPath = active_video_path, contentHash = content_hash,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.GetComboMoves.toComboMove() = ComboMove(
        id = id, comboId = combo_id, moveId = move_id,
        sequenceIndex = sequence_index.toInt(),
        moveName = move_name ?: "", moveState = move_state ?: "NEW",
        moveCategory = move_category ?: "default"
    )

    private fun com.breakdex.db.GetFsrsCard.toFsrsCard() = FsrsCard(
        entityId = entity_id, entityType = entity_type,
        stability = stability, difficulty = difficulty,
        due = Instant.fromEpochMilliseconds(due),
        lastReview = last_review?.let { Instant.fromEpochMilliseconds(it) },
        reps = reps.toInt(), lapses = lapses.toInt(),
        fsrsState = fsrs_state.toInt()
    )

    private fun com.breakdex.db.GetDueCards.toFsrsCard() = FsrsCard(
        entityId = entity_id, entityType = entity_type,
        stability = stability, difficulty = difficulty,
        due = Instant.fromEpochMilliseconds(due),
        lastReview = last_review?.let { Instant.fromEpochMilliseconds(it) },
        reps = reps.toInt(), lapses = lapses.toInt(),
        fsrsState = fsrs_state.toInt()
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

    private fun com.breakdex.db.GetRecentReviews.toReview() = Review(
        id = id, rating = ReviewRating.fromString(rating),
        reviewType = ReviewType.fromString(review_type),
        moveId = move_id, comboId = combo_id,
        entityIdSnapshot = entity_id_snapshot, entityType = entity_type,
        entityDisplayName = entity_display_name, entityCategory = entity_category,
        fsrsPreState = fsrs_pre_state?.toInt(), fsrsPostState = fsrs_post_state?.toInt(),
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.GetAllDecks.toDeck() = Deck(
        id = id, name = name, deckType = deck_type,
        filterCriteria = filter_criteria, sessionSize = session_size.toInt(),
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.GetDeckMoves.toMoveFromDeck() = Move(
        id = move_id, name = move_name ?: "Unknown",
        learningState = LearningState.fromString(learning_state ?: "NEW"),
        category = category ?: "default", videoPath = video_path
    )
}

data class FsrsCardWithMove(
    val card: FsrsCard,
    val move: Move?
) {
    val toReviewableItem: ReviewableItemWithCard
        get() {
            val item = if (move != null) ReviewableMove(move) else {
                ReviewableMove(Move(id = card.entityId, name = "Unknown"))
            }
            return ReviewableItemWithCard(item, card)
        }
}
