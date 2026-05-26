package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.BattleDifficulty
import com.breakdex.domain.model.BattleResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class BattleResultsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<BattleResult>> =
        q.getAllBattleResults().asFlow().mapToList(io).map { list ->
            list.map { it.toBattleResult() }
        }

    fun getById(id: String): Flow<BattleResult?> =
        q.getBattleResultById(id).asFlow().mapToOneOrNull(io).map { it?.toBattleResult() }

    fun getRecent(limit: Int = 10): Flow<List<BattleResult>> =
        q.getRecentBattleResults(limit.toLong()).asFlow().mapToList(io).map { list ->
            list.map { it.toBattleResult() }
        }

    suspend fun getBestScore(): Long = withContext(io) {
        q.getBestScore().executeAsOneOrNull()?.MAX ?: 0L
    }

    suspend fun insert(result: BattleResult) = withContext(io) {
        q.insertBattleResult(result.id, result.score.toLong(), result.movesReviewed.toLong(),
            result.difficulty.dbValue, result.longestStreak.toLong(),
            result.durationSeconds.toLong(), result.completedAt.toEpochMilliseconds())
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteBattleResult(id) }

    private fun com.breakdex.db.Battle_results.toBattleResult() = BattleResult(
        id = id, score = score.toInt(), movesReviewed = moves_reviewed.toInt(),
        difficulty = BattleDifficulty.fromString(difficulty),
        longestStreak = longest_streak.toInt(),
        durationSeconds = duration_seconds.toInt(),
        completedAt = Instant.fromEpochMilliseconds(completed_at)
    )
}
