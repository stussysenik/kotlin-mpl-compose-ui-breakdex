package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.Deck
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.Move
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class DecksDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<Deck>> =
        q.getAllDecks().asFlow().mapToList(io).map { list -> list.map { it.toDeck() } }

    fun getById(id: String): Flow<Deck?> =
        q.getDeckById(id).asFlow().mapToOneOrNull(io).map { it?.toDeck() }

    fun getMoves(deckId: String): Flow<List<Move>> =
        q.getDeckMoves(deckId).asFlow().mapToList(io).map { list ->
            list.map { row ->
                Move(
                    id = row.move_id, name = row.move_name ?: "Unknown",
                    learningState = LearningState.fromString(row.learning_state ?: "NEW"),
                    category = row.category ?: "default", videoPath = row.video_path
                )
            }
        }

    suspend fun insert(deck: Deck) = withContext(io) {
        q.insertDeck(
            deck.id, deck.name, deck.deckType, deck.filterCriteria,
            deck.sessionSize.toLong(), deck.createdAt.toEpochMilliseconds()
        )
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteDeck(id) }

    suspend fun addMove(deckId: String, moveId: String) = withContext(io) {
        q.insertDeckMove(deckId, moveId)
    }

    suspend fun removeMove(deckId: String, moveId: String) = withContext(io) {
        q.removeDeckMove(deckId, moveId)
    }

    private fun com.breakdex.db.Decks.toDeck() = Deck(
        id = id, name = name, deckType = deck_type,
        filterCriteria = filter_criteria, sessionSize = session_size.toInt(),
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
