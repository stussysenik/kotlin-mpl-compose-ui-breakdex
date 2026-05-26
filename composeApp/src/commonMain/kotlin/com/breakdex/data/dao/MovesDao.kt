package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.LearningState
import com.breakdex.domain.model.Move
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class MovesDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<Move>> =
        q.getAllMoves().asFlow().mapToList(io).map { list -> list.map { it.toMove() } }

    fun getById(id: String): Flow<Move?> =
        q.getMoveById(id).asFlow().mapToOneOrNull(io).map { it?.toMove() }

    fun getByCategory(category: String): Flow<List<Move>> =
        q.getMovesByCategory(category).asFlow().mapToList(io).map { list -> list.map { it.toMove() } }

    fun getAllCategories(): Flow<List<String>> =
        q.getAllCategories().asFlow().mapToList(io)

    fun search(query: String): Flow<List<Move>> =
        q.searchMoves(query).asFlow().mapToList(io).map { list -> list.map { it.toMove() } }

    suspend fun getArchived(): List<Move> = withContext(io) {
        q.getArchivedMoves().executeAsList().map { it.toMove() }
    }

    suspend fun getByContentHash(hash: String): List<Move> = withContext(io) {
        q.getMovesByContentHash(hash).executeAsList().map { it.toMove() }
    }

    suspend fun insert(move: Move) = withContext(io) {
        q.insertMove(
            move.id, move.name, move.learningState.dbValue, move.category,
            move.videoPath, move.originalVideoName, move.notes, move.imagePaths,
            move.contentHash, move.moveCount.toLong(), move.createdAt.toEpochMilliseconds()
        )
    }

    suspend fun update(move: Move) = withContext(io) {
        q.updateMove(
            move.name, move.learningState.dbValue, move.category,
            move.videoPath, move.originalVideoName, move.notes, move.imagePaths,
            move.contentHash, move.moveCount.toLong(),
            move.archivedAt?.toEpochMilliseconds(), move.archiveReason, move.id
        )
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteMove(id) }

    suspend fun archive(id: String) = withContext(io) {
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        q.archiveMove(now, id)
    }

    suspend fun restore(id: String) = withContext(io) { q.restoreMove(id) }

    suspend fun countAll(): Long = withContext(io) { q.countAllMoves().executeAsOne() }

    private fun com.breakdex.db.Moves.toMove() = Move(
        id = id, name = name, learningState = LearningState.fromString(learning_state),
        category = category, videoPath = video_path, originalVideoName = original_video_name,
        notes = notes, imagePaths = image_paths, contentHash = content_hash,
        moveCount = move_count.toInt(), archivedAt = archived_at?.let { Instant.fromEpochMilliseconds(it) },
        archiveReason = archive_reason, createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.GetArchivedMoves.toMove() = Move(
        id = id, name = name, learningState = LearningState.fromString(learning_state),
        category = category, videoPath = video_path, originalVideoName = original_video_name,
        notes = notes, imagePaths = image_paths, contentHash = content_hash,
        moveCount = move_count.toInt(), archivedAt = Instant.fromEpochMilliseconds(archived_at),
        archiveReason = archive_reason, createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
