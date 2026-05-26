package com.breakdex.data

import com.breakdex.data.dao.AchievementsDao
import com.breakdex.data.dao.AssetCopiesDao
import com.breakdex.data.dao.AssetManifestDao
import com.breakdex.data.dao.AuraDao
import com.breakdex.data.dao.BattleResultsDao
import com.breakdex.data.dao.CombosDao
import com.breakdex.data.dao.DecksDao
import com.breakdex.data.dao.FsrsCardsDao
import com.breakdex.data.dao.LabsDao
import com.breakdex.data.dao.MoveNoteEntriesDao
import com.breakdex.data.dao.MovesDao
import com.breakdex.data.dao.ProvenanceEventsDao
import com.breakdex.data.dao.ReviewStatsData
import com.breakdex.data.dao.ReviewsDao
import com.breakdex.data.dao.SetsDao
import com.breakdex.data.dao.SyncLogDao
import com.breakdex.data.dao.SyncOperationsDao
import com.breakdex.data.dao.SyncProvidersDao
import com.breakdex.domain.fsrs.FsrsScheduler
import com.breakdex.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.Clock

class BreakdexRepository(
    val moves: MovesDao,
    val combos: CombosDao,
    val reviews: ReviewsDao,
    val fsrsCards: FsrsCardsDao,
    val decks: DecksDao,
    val labs: LabsDao,
    val achievements: AchievementsDao,
    val aura: AuraDao,
    val sets: SetsDao,
    val assetManifest: AssetManifestDao,
    val assetCopies: AssetCopiesDao,
    val syncOperations: SyncOperationsDao,
    val syncProviders: SyncProvidersDao,
    val syncLog: SyncLogDao,
    val provenanceEvents: ProvenanceEventsDao,
    val moveNoteEntries: MoveNoteEntriesDao,
    val battleResults: BattleResultsDao,
    private val scheduler: FsrsScheduler
) {
    private val io = Dispatchers.Default

    suspend fun processReview(
        entityId: String,
        rating: ReviewRating,
        entityType: String = "move"
    ): FsrsReviewResult = withContext(io) {
        val card = fsrsCards.findOrCreate(entityId, entityType) { eId, eType ->
            scheduler.initCard(eId, eType)
        }
        val result = scheduler.reviewCard(card, rating)
        val newReps = if (rating != ReviewRating.AGAIN) card.reps + 1 else 0
        val newLapses = if (rating == ReviewRating.AGAIN && card.fsrsState == 2) card.lapses + 1 else card.lapses
        val updated = card.copy(
            stability = result.stability, difficulty = result.difficulty,
            due = result.dueDate, lastReview = Clock.System.now(),
            reps = newReps, lapses = newLapses, fsrsState = result.postState
        )
        fsrsCards.upsert(updated)
        result
    }

    fun getAllMoves(): Flow<List<Move>> = moves.getAll()
    fun getMoveById(id: String): Flow<Move?> = moves.getById(id)
    fun getMovesByCategory(category: String): Flow<List<Move>> = moves.getByCategory(category)
    fun getAllCategories(): Flow<List<String>> = moves.getAllCategories()
    suspend fun insertMove(move: Move) = moves.insert(move)
    suspend fun updateMove(move: Move) = moves.update(move)
    suspend fun deleteMove(id: String) = moves.delete(id)
    suspend fun archiveMove(id: String) = moves.archive(id)
    suspend fun restoreMove(id: String) = moves.restore(id)
    suspend fun getArchivedMoves(): List<Move> = moves.getArchived()
    suspend fun countAllMoves(): Long = moves.countAll()
    fun searchMoves(query: String): Flow<List<Move>> = moves.search(query)

    fun getAllCombos(): Flow<List<Combo>> = combos.getAll()
    fun getComboById(id: String): Flow<Combo?> = combos.getById(id)
    fun getComboMoves(comboId: String): Flow<List<ComboMove>> = combos.getMoves(comboId)
    suspend fun insertCombo(combo: Combo) = combos.insert(combo)
    suspend fun deleteCombo(id: String) = combos.delete(id)
    suspend fun insertComboMove(comboId: String, moveId: String, index: Int) = combos.addMove(comboId, moveId, index)

    fun getFsrsCard(entityId: String, entityType: String = "move"): Flow<FsrsCard?> = fsrsCards.getById(entityId, entityType)
    fun getDueCards(): Flow<List<FsrsCardsDao.FsrsCardWithMoveView>> = fsrsCards.getDueCards()
    fun getCardsByState(state: Int): Flow<List<FsrsCardsDao.FsrsCardWithMoveView>> = fsrsCards.getByState(state)
    suspend fun upsertFsrsCard(card: FsrsCard) = fsrsCards.upsert(card)
    suspend fun ensureCard(entityId: String, entityType: String = "move"): FsrsCard = fsrsCards.findOrCreate(entityId, entityType) { eId, eType -> scheduler.initCard(eId, eType) }
    suspend fun getAllDueCardsSnapshot(): List<FsrsCardsDao.FsrsCardWithMoveView> = fsrsCards.getAllDueCardsSnapshot()

    suspend fun insertReview(review: Review) = reviews.insert(review)
    fun getRecentReviews(limit: Int = 50): Flow<List<Review>> = reviews.getRecent(limit)
    suspend fun getReviewStats(): ReviewStatsData = reviews.getStats()

    fun getAllDecks(): Flow<List<Deck>> = decks.getAll()
    fun getDeckById(id: String): Flow<Deck?> = decks.getById(id)
    suspend fun insertDeck(deck: Deck) = decks.insert(deck)
    suspend fun deleteDeck(id: String) = decks.delete(id)
    suspend fun addDeckMove(deckId: String, moveId: String) = decks.addMove(deckId, moveId)
    suspend fun removeDeckMove(deckId: String, moveId: String) = decks.removeMove(deckId, moveId)
    fun getDeckMoves(deckId: String): Flow<List<Move>> = decks.getMoves(deckId)
}
