package com.breakdex.service

import com.breakdex.data.dao.DecksDao
import com.breakdex.data.dao.FsrsCardsDao
import com.breakdex.data.dao.MovesDao
import com.breakdex.data.dao.ReviewsDao
import com.breakdex.domain.model.*
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

class DeckService(
    private val decksDao: DecksDao,
    private val movesDao: MovesDao,
    private val fsrsCardsDao: FsrsCardsDao,
    private val reviewsDao: ReviewsDao
) {
    fun getAll(): Flow<List<Deck>> = decksDao.getAll()

    fun getById(id: String): Flow<Deck?> = decksDao.getById(id)

    fun getMoves(deckId: String): Flow<List<Move>> = decksDao.getMoves(deckId)

    suspend fun create(name: String, deckType: String = "smart", filterCriteria: String? = null, sessionSize: Int = 10): Deck {
        val deck = Deck(
            id = uuid4().toString(), name = name, deckType = deckType,
            filterCriteria = filterCriteria, sessionSize = sessionSize,
            createdAt = Clock.System.now()
        )
        decksDao.insert(deck)
        return deck
    }

    suspend fun delete(id: String) = decksDao.delete(id)

    suspend fun addMove(deckId: String, moveId: String) = decksDao.addMove(deckId, moveId)

    suspend fun removeMove(deckId: String, moveId: String) = decksDao.removeMove(deckId, moveId)

    fun getDeckReviewSession(deckId: String): Flow<DeckReviewSession> =
        combine(
            decksDao.getById(deckId),
            decksDao.getMoves(deckId).map { it.size }
        ) { deck, moveCount ->
            DeckReviewSession(
                deckId = deckId,
                deckName = deck?.name ?: "Unknown",
                totalMoves = moveCount,
                completedMoves = 0
            )
        }

    suspend fun startReviewSession(deckId: String): List<ReviewableItemWithCard> {
        val moves = decksDao.getMoves(deckId).first()
        return moves.mapNotNull { move ->
            val card = fsrsCardsDao.findOrCreate(move.id, "move") { eId, eType ->
                FsrsCard(entityId = eId, entityType = eType, due = Clock.System.now())
            }
            if (move.archivedAt == null) {
                ReviewableItemWithCard(ReviewableMove(move), card)
            } else null
        }
    }
}
