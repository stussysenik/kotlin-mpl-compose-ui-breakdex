package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.Achievement
import com.breakdex.domain.model.AchievementTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class AchievementsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<Achievement>> =
        q.getAllAchievements().asFlow().mapToList(io).map { list -> list.map { it.toAchievement() } }

    fun getById(id: String): Flow<Achievement?> =
        q.getAchievementById(id).asFlow().mapToOneOrNull(io).map { it?.toAchievement() }

    fun getByMove(moveId: String): Flow<List<Achievement>> =
        q.getAchievementsByMove(moveId).asFlow().mapToList(io).map { list ->
            list.map { it.toAchievement() }
        }

    suspend fun getTierCounts(): Map<String, Long> = withContext(io) {
        q.getAchievementTierCounts().executeAsList().associate { row ->
            row.tier to (row.count ?: 0L)
        }
    }

    suspend fun insert(achievement: Achievement) = withContext(io) {
        q.insertAchievement(
            achievement.id, achievement.moveId, achievement.tier.dbValue,
            achievement.achievedAt.toEpochMilliseconds()
        )
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteAchievement(id) }

    private fun com.breakdex.db.Achievements.toAchievement() = Achievement(
        id = id, moveId = move_id,
        tier = AchievementTier.fromString(tier),
        achievedAt = Instant.fromEpochMilliseconds(achieved_at)
    )
}
