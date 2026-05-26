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

enum class BattleDifficulty(val displayText: String, val dbValue: String) {
    EASY("Easy", "EASY"), MEDIUM("Medium", "MEDIUM"), HARD("Hard", "HARD");

    companion object {
        fun fromString(value: String): BattleDifficulty = when (value) {
            "MEDIUM" -> MEDIUM
            "HARD" -> HARD
            else -> EASY
        }
    }
}

enum class LabType(val dbValue: String) {
    PROJECT("PROJECT"), SET("SET");

    companion object {
        fun fromString(value: String): LabType = when (value) {
            "SET" -> SET
            else -> PROJECT
        }
    }
}

enum class LabStatus(val dbValue: String) {
    IDEA("IDEA"), ATTEMPTING("ATTEMPTING"), LANDED("LANDED"), CLEAN("CLEAN");

    companion object {
        fun fromString(value: String): LabStatus = when (value) {
            "ATTEMPTING" -> ATTEMPTING
            "LANDED" -> LANDED
            "CLEAN" -> CLEAN
            else -> IDEA
        }
    }
}

enum class AchievementTier(val displayText: String, val dbValue: String) {
    SEED("Seed", "SEED"), SPROUTING("Sprouting", "SPROUTING"),
    GROWING("Growing", "GROWING"), MASTERED("Mastered", "MASTERED");

    companion object {
        fun fromString(value: String): AchievementTier = when (value) {
            "SPROUTING" -> SPROUTING
            "GROWING" -> GROWING
            "MASTERED" -> MASTERED
            else -> SEED
        }
    }
}

enum class AuraAffinity(val displayText: String, val dbValue: String) {
    NATURAL("Natural", "NATURAL"), POSSIBLE("Possible", "POSSIBLE"),
    STRETCH("Stretch", "STRETCH");

    companion object {
        fun fromString(value: String): AuraAffinity = when (value) {
            "POSSIBLE" -> POSSIBLE
            "STRETCH" -> STRETCH
            else -> NATURAL
        }
    }
}

enum class ViewingMode { BLUE, MARKER }

enum class FontChoice(val displayName: String) {
    INTER("Inter"), OUTFIT("Outfit"), POPPINS("Poppins"),
    SPACE_MONO("Space Mono"), JETBRAINS_MONO("JetBrains Mono"), SYSTEM("System")
}

enum class SyncOperationType { CREATE, UPDATE, DELETE, UPLOAD, DOWNLOAD }

enum class SyncOperationStatus { PENDING, IN_PROGRESS, COMPLETED, FAILED }
