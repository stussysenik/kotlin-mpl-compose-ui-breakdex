package com.breakdex.domain.state

import com.breakdex.domain.model.BattleDifficulty
import kotlinx.datetime.Instant

sealed class BattleState {
    data object Idle : BattleState()
    data class Ready(
        val totalMoves: Int,
        val durationSeconds: Int,
        val difficulty: BattleDifficulty
    ) : BattleState()
    data class Active(
        val currentMoveIndex: Int,
        val totalMoves: Int,
        val score: Int,
        val streak: Int,
        val longestStreak: Int,
        val remainingSeconds: Int,
        val elapsedSeconds: Int
    ) : BattleState()
    data class Scoring(
        val currentMoveIndex: Int,
        val totalMoves: Int,
        val score: Int,
        val streak: Int,
        val longestStreak: Int,
        val isCorrect: Boolean
    ) : BattleState()
    data class Results(
        val score: Int,
        val totalMoves: Int,
        val difficulty: BattleDifficulty,
        val longestStreak: Int,
        val durationSeconds: Int,
        val correctCount: Int,
        val accuracyPercent: Int
    ) : BattleState()
}

sealed class MoveDetailState {
    data object Idle : MoveDetailState()
    data class Renaming(
        val currentName: String,
        val newName: String
    ) : MoveDetailState()
    data class SavingName(
        val name: String
    ) : MoveDetailState()
    data object ConfirmingDelete : MoveDetailState()
    data object Deleting : MoveDetailState()
    data object Gone : MoveDetailState()
}

sealed class MoveDetailEvent {
    data class StartRename(val currentName: String) : MoveDetailEvent()
    data class ConfirmRename(val newName: String) : MoveDetailEvent()
    data object CancelRename : MoveDetailEvent()
    data object RequestDelete : MoveDetailEvent()
    data object ConfirmDelete : MoveDetailEvent()
    data object CancelDelete : MoveDetailEvent()
    data object DeleteComplete : MoveDetailEvent()
    data object RenameComplete : MoveDetailEvent()
}

sealed class LoadingState {
    data object Idle : LoadingState()
    data class Loading(
        val progress: Float = 0f
    ) : LoadingState()
    data class Downloading(
        val progress: Float = 0f,
        val bytesDownloaded: Long = 0,
        val totalBytes: Long = 0
    ) : LoadingState()
    data object Ready : LoadingState()
    data object Timeout : LoadingState()
    data class Error(
        val message: String
    ) : LoadingState()
    data class Retrying(
        val attempt: Int,
        val maxAttempts: Int = 3
    ) : LoadingState()
}
