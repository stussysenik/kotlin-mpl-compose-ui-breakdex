package com.breakdex.domain.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

data class Move(
    val id: String,
    val name: String,
    val learningState: LearningState = LearningState.NEW,
    val category: String = "default",
    val videoPath: String? = null,
    val originalVideoName: String? = null,
    val notes: String? = null,
    val imagePaths: String? = null,
    val contentHash: String? = null,
    val moveCount: Int = 4,
    val archivedAt: Instant? = null,
    val archiveReason: String? = null,
    val createdAt: Instant = Clock.System.now()
)

data class Combo(
    val id: String,
    val name: String,
    val notes: String? = null,
    val activeVideoPath: String? = null,
    val contentHash: String? = null,
    val createdAt: Instant = Clock.System.now()
)

data class ComboMove(
    val id: String,
    val comboId: String,
    val moveId: String,
    val sequenceIndex: Int = 0,
    val moveName: String = "",
    val moveState: String = "NEW",
    val moveCategory: String = "default"
)

data class FsrsCard(
    val entityId: String,
    val entityType: String = "move",
    val stability: Double = 0.0,
    val difficulty: Double = 0.0,
    val due: Instant,
    val lastReview: Instant? = null,
    val reps: Int = 0,
    val lapses: Int = 0,
    val fsrsState: Int = 0
)

data class Deck(
    val id: String,
    val name: String,
    val deckType: String = "smart",
    val filterCriteria: String? = null,
    val sessionSize: Int = 10,
    val createdAt: Instant = Clock.System.now()
)

data class Review(
    val id: String,
    val rating: ReviewRating,
    val reviewType: ReviewType,
    val moveId: String? = null,
    val comboId: String? = null,
    val entityIdSnapshot: String? = null,
    val entityType: String? = null,
    val entityDisplayName: String? = null,
    val entityCategory: String? = null,
    val fsrsPreState: Int? = null,
    val fsrsPostState: Int? = null,
    val createdAt: Instant = Clock.System.now()
)

data class TrainingSet(
    val id: String,
    val name: String,
    val description: String? = null,
    val learningState: String = "NEW",
    val moveIds: String? = null,
    val createdAt: Instant = Clock.System.now(),
    val updatedAt: Instant = Clock.System.now()
)

data class SetItem(
    val id: String,
    val setId: String,
    val itemType: String,
    val itemId: String,
    val position: Int = 0,
    val itemName: String = ""
)

data class BattleResult(
    val id: String,
    val score: Int,
    val movesReviewed: Int,
    val difficulty: BattleDifficulty,
    val longestStreak: Int,
    val durationSeconds: Int,
    val completedAt: Instant
)

data class Lab(
    val id: String,
    val name: String,
    val labType: LabType,
    val status: LabStatus,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class Milestone(
    val id: String,
    val labId: String,
    val title: String,
    val completedAt: Instant
)

data class LabEntry(
    val id: String,
    val labId: String,
    val content: String,
    val videoPath: String? = null,
    val createdAt: Instant
)

data class Achievement(
    val id: String,
    val moveId: String,
    val tier: AchievementTier,
    val achievedAt: Instant
)

data class AuraLink(
    val fromMoveId: String,
    val toMoveId: String,
    val affinity: AuraAffinity,
    val createdAt: Instant
)

data class AuraPreset(
    val id: String,
    val name: String,
    val isDefault: Boolean = false,
    val createdAt: Instant
)

data class AssetManifest(
    val contentHash: String,
    val fileSizeBytes: Long,
    val localPath: String,
    val mimeType: String,
    val sourceType: String,
    val createdAt: Instant
)

data class AssetCopy(
    val id: String,
    val contentHash: String,
    val provider: String,
    val remotePath: String? = null,
    val status: String = "pending",
    val uploadedAt: Instant? = null
)

data class SyncProvider(
    val id: String,
    val providerType: String,
    val displayName: String,
    val enabled: Boolean = true,
    val configJson: String? = null,
    val createdAt: Instant
)

data class SyncOperation(
    val id: String,
    val contentHash: String,
    val operationType: String,
    val status: String = "pending",
    val priority: Int = 0,
    val retryCount: Int = 0,
    val createdAt: Instant
)

data class ProvenanceEvent(
    val id: String,
    val entityType: String,
    val entityId: String,
    val eventType: String,
    val timestamp: Instant,
    val metadata: String? = null
)

data class MoveNoteEntry(
    val id: String,
    val moveId: String,
    val body: String,
    val createdAt: Instant
)

data class SyncLog(
    val id: String,
    val entityId: String,
    val entityTable: String,
    val action: String,
    val synced: Boolean = false,
    val videoSynced: Boolean = false,
    val createdAt: Instant
)
