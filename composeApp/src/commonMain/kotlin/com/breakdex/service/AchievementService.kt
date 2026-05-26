package com.breakdex.service

import com.breakdex.data.dao.AchievementsDao
import com.breakdex.data.dao.FsrsCardsDao
import com.breakdex.data.dao.ReviewsDao
import com.breakdex.domain.model.Achievement
import com.breakdex.domain.model.AchievementTier
import com.breakdex.domain.model.FsrsCard
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock

class AchievementService(
    private val achievementsDao: AchievementsDao,
    private val fsrsCardsDao: FsrsCardsDao,
    private val reviewsDao: ReviewsDao
) {
    fun getByMove(moveId: String): Flow<List<Achievement>> = achievementsDao.getByMove(moveId)

    fun getAll(): Flow<List<Achievement>> = achievementsDao.getAll()

    suspend fun getTierCounts(): Map<String, Long> = achievementsDao.getTierCounts()

    suspend fun calculateAndAdvance(moveId: String): AchievementTier? {
        val existingAchievements = achievementsDao.getByMove(moveId).let { it }
        val highestTier = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            existingAchievements.first()
        }.maxByOrNull { it.tier.ordinal }?.tier

        val card = fsrsCardsDao.findOrCreate(moveId, "move") { eId, eType ->
            FsrsCard(entityId = eId, entityType = eType, due = Clock.System.now())
        }

        val newTier: AchievementTier = when {
            card.reps >= 3 && card.lapses == 0 && highestTier == null -> AchievementTier.SEED
            card.reps >= 10 && card.stability >= 1.0 &&
                (highestTier == null || highestTier == AchievementTier.SEED) -> AchievementTier.SPROUTING
            card.reps >= 30 && card.stability >= 7.0 &&
                (highestTier == null || highestTier.ordinal < AchievementTier.GROWING.ordinal) -> AchievementTier.GROWING
            card.reps >= 100 && card.stability >= 30.0 &&
                (highestTier == null || highestTier.ordinal < AchievementTier.MASTERED.ordinal) -> AchievementTier.MASTERED
            else -> return highestTier
        }

        val achievement = Achievement(
            id = uuid4().toString(), moveId = moveId,
            tier = newTier, achievedAt = Clock.System.now()
        )
        achievementsDao.insert(achievement)
        return newTier
    }
}
