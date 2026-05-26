package com.breakdex.domain.model

enum class LearningState(val dbValue: String, val displayText: String) {
    NEW("NEW", "New"),
    LEARNING("LEARNING", "Learning"),
    MASTERY("MASTERY", "Mastery");

    companion object {
        fun fromString(value: String): LearningState = when (value) {
            "MASTERY" -> MASTERY
            "LEARNING" -> LEARNING
            else -> NEW
        }

        fun fromFsrsState(fsrsState: Int): LearningState = when (fsrsState) {
            2 -> MASTERY
            1, 3 -> LEARNING
            else -> NEW
        }
    }
}

enum class ReviewRating(val dbValue: String, val displayText: String) {
    AGAIN("AGAIN", "Again"),
    HARD("HARD", "Hard"),
    GOOD("GOOD", "Good"),
    EASY("EASY", "Easy");

    companion object {
        fun fromString(value: String): ReviewRating = when (value) {
            "HARD" -> HARD
            "GOOD" -> GOOD
            "EASY" -> EASY
            else -> AGAIN
        }
    }
}

enum class ReviewType(val dbValue: String) {
    MOVE("MOVE"),
    COMBO("COMBO"),
    MANUAL("MANUAL");

    companion object {
        fun fromString(value: String): ReviewType = when (value) {
            "COMBO" -> COMBO
            "MANUAL" -> MANUAL
            else -> MOVE
        }
    }
}

enum class AppMode { ANKI, PARTY }

enum class ReviewMode { REVIEW, DECK }

enum class FsrsState(val value: Int) {
    NEW(0),
    LEARNING(1),
    REVIEW(2),
    RELEARNING(3);

    companion object {
        fun fromValue(v: Int): FsrsState = when (v) {
            1 -> LEARNING
            2 -> REVIEW
            3 -> RELEARNING
            else -> NEW
        }
    }
}
