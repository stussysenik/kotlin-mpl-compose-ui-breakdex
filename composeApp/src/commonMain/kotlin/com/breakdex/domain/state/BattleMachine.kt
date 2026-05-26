package com.breakdex.domain.state

import com.breakdex.domain.model.BattleDifficulty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class BattleEvent {
    data class Start(
        val totalMoves: Int,
        val durationSeconds: Int,
        val difficulty: BattleDifficulty
    ) : BattleEvent()

    data object Begin : BattleEvent()
    data object Tick : BattleEvent()
    data class Score(val isCorrect: Boolean) : BattleEvent()
    data object NextMove : BattleEvent()
    data object TimeUp : BattleEvent()
    data object Dismiss : BattleEvent()
}

class BattleMachine : Machine<BattleState, BattleEvent>(BattleState.Idle) {

    private var timerJob: Job? = null
    private var scoringJob: Job? = null

    fun startTimer(scope: CoroutineScope, onTick: (() -> Unit)? = null) {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (true) {
                delay(1000L)
                val current = snapshot()
                if (current is BattleState.Active) {
                    if (current.remainingSeconds <= 0) {
                        send(BattleEvent.TimeUp)
                        return@launch
                    }
                    send(BattleEvent.Tick)
                    onTick?.invoke()
                } else {
                    return@launch
                }
            }
        }
    }

    fun startScoringAutoAdvance(scope: CoroutineScope) {
        scoringJob?.cancel()
        scoringJob = scope.launch {
            delay(1500L)
            if (snapshot() is BattleState.Scoring) {
                send(BattleEvent.NextMove)
            }
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        scoringJob?.cancel()
        scoringJob = null
    }

    override fun transition(state: BattleState, event: BattleEvent): BattleState = when (state) {
        is BattleState.Idle -> when (event) {
            is BattleEvent.Start -> BattleState.Ready(
                totalMoves = event.totalMoves,
                durationSeconds = event.durationSeconds,
                difficulty = event.difficulty
            )
            else -> state
        }
        is BattleState.Ready -> when (event) {
            is BattleEvent.Begin -> BattleState.Active(
                currentMoveIndex = 0,
                totalMoves = state.totalMoves,
                score = 0,
                streak = 0,
                longestStreak = 0,
                remainingSeconds = state.durationSeconds,
                elapsedSeconds = 0
            )
            is BattleEvent.Dismiss -> BattleState.Idle
            else -> state
        }
        is BattleState.Active -> when (event) {
            is BattleEvent.Tick -> state.copy(
                remainingSeconds = (state.remainingSeconds - 1).coerceAtLeast(0),
                elapsedSeconds = state.elapsedSeconds + 1
            )
            is BattleEvent.Score -> {
                val newStreak = if (event.isCorrect) state.streak + 1 else 0
                val newLongestStreak = maxOf(state.longestStreak, newStreak)
                val newScore = if (event.isCorrect) state.score + 1 else state.score
                BattleState.Scoring(
                    currentMoveIndex = state.currentMoveIndex,
                    totalMoves = state.totalMoves,
                    score = newScore,
                    streak = newStreak,
                    longestStreak = newLongestStreak,
                    isCorrect = event.isCorrect
                )
            }
            is BattleEvent.TimeUp -> BattleState.Results(
                score = state.score,
                totalMoves = state.totalMoves,
                difficulty = BattleDifficulty.MEDIUM,
                longestStreak = state.longestStreak,
                durationSeconds = state.elapsedSeconds,
                correctCount = state.score,
                accuracyPercent = if (state.currentMoveIndex > 0) state.score * 100 / state.currentMoveIndex else 0
            )
            else -> state
        }
        is BattleState.Scoring -> when (event) {
            is BattleEvent.NextMove -> {
                val nextIndex = state.currentMoveIndex + 1
                if (nextIndex >= state.totalMoves) {
                    BattleState.Results(
                        score = state.score,
                        totalMoves = state.totalMoves,
                        difficulty = BattleDifficulty.MEDIUM,
                        longestStreak = state.longestStreak,
                        durationSeconds = 0,
                        correctCount = state.score,
                        accuracyPercent = state.score * 100 / state.totalMoves
                    )
                } else {
                    BattleState.Active(
                        currentMoveIndex = nextIndex,
                        totalMoves = state.totalMoves,
                        score = state.score,
                        streak = state.streak,
                        longestStreak = state.longestStreak,
                        remainingSeconds = 0,
                        elapsedSeconds = 0
                    )
                }
            }
            is BattleEvent.TimeUp -> BattleState.Results(
                score = state.score,
                totalMoves = state.totalMoves,
                difficulty = BattleDifficulty.MEDIUM,
                longestStreak = state.longestStreak,
                durationSeconds = 0,
                correctCount = state.score,
                accuracyPercent = state.score * 100 / state.totalMoves
            )
            else -> state
        }
        is BattleState.Results -> when (event) {
            is BattleEvent.Dismiss -> BattleState.Idle
            else -> state
        }
    }
}
