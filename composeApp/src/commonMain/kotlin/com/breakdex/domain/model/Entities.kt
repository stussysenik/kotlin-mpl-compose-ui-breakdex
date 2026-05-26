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
