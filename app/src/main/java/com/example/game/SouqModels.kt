package com.example.game

const val SHELF_CAPACITY = 4
const val HINT_COST_COINS = 10

/**
 * Five logical item slots whose visual art and Arabic name transform per city/season chapter.
 */
enum class SouqItem(val code: Char) {
    DATES('D'),
    SPICES('S'),
    TEA('T'),
    POMEGRANATE('P'),
    LANTERN('L');

    fun localizedNameRes(chapter: ChapterId): Int = chapter.itemNameRes(this)
}

enum class Difficulty(val labelResId: Int) {
    EASY(com.example.R.string.diff_easy),
    MEDIUM(com.example.R.string.diff_medium),
    HARD(com.example.R.string.diff_hard),
    MASTER(com.example.R.string.diff_master)
}

/**
 * A single level layout. Each inner list represents one shelf ordered bottom -> top.
 */
data class LevelDefinition(
    val number: Int,
    val difficulty: Difficulty,
    val targetMoves: Int,
    val shelves: List<List<SouqItem>>
) {
    val chapter: ChapterId
        get() = ChapterId.forLevel(number)
}

enum class VendorMood {
    IDLE,
    THINKING,
    HAPPY,
    PROUD,
    CONFUSED,
    VICTORY
}

enum class GameScreen {
    HOME,
    LEVELS,
    GAME
}

data class ActiveMoveAnimation(
    val id: Long,
    val item: SouqItem,
    val fromShelf: Int,
    val fromSlot: Int,
    val toShelf: Int,
    val toSlot: Int
)

data class PlayerProgress(
    val highestUnlockedLevel: Int = 1,
    val completedLevels: Set<Int> = emptySet(),
    val bestMoves: Map<Int, Int> = emptyMap(),
    val stars: Map<Int, Int> = emptyMap(),
    val lastLevel: Int = 1,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val coins: Int = 30,
    val timeOfDay: TimeOfDay = TimeOfDay.DAY
) {
    val completedChaptersCount: Int
        get() = ChapterId.entries.count { chapter ->
            (chapter.startLevel..chapter.endLevel).all { it in completedLevels }
        }

    fun isChapterCompleted(chapter: ChapterId): Boolean {
        return (chapter.startLevel..chapter.endLevel).all { it in completedLevels }
    }

    fun isChapterUnlocked(chapter: ChapterId): Boolean {
        return highestUnlockedLevel >= chapter.startLevel
    }
}

data class GameUiState(
    val screen: GameScreen = GameScreen.HOME,
    val currentLevelNumber: Int = 1,
    val shelves: List<List<SouqItem>> = emptyList(),
    val selectedShelfIndex: Int? = null,
    val hintPair: Pair<Int, Int>? = null,
    val moveCount: Int = 0,
    val undoStack: List<List<List<SouqItem>>> = emptyList(),
    val isWon: Boolean = false,
    val earnedStars: Int = 0,
    val coinsEarnedOnWin: Int = 0,
    val chapterJustUnlocked: ChapterId? = null,
    val isNewBest: Boolean = false,
    val vendorMood: VendorMood = VendorMood.IDLE,
    val vendorMessageResId: Int = com.example.R.string.vendor_idle_1,
    val activeMove: ActiveMoveAnimation? = null,
    val invalidShelfIndex: Int? = null,
    val invalidPulseId: Long = 0L,
    val recentlyCompletedShelf: Int? = null,
    val completionPulseId: Long = 0L,
    val progress: PlayerProgress = PlayerProgress()
) {
    val currentLevel: LevelDefinition
        get() = SouqLevels.byNumber(currentLevelNumber)

    val currentChapter: ChapterId
        get() = ChapterId.forLevel(currentLevelNumber)

    val canUndo: Boolean
        get() = undoStack.isNotEmpty() && !isWon

    val totalCompletedCount: Int
        get() = progress.completedLevels.size
}
