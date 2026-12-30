package com.example.game

import android.content.Context
import android.content.SharedPreferences

/**
 * Offline progress persistence backed by SharedPreferences.
 * Stores unlocked level (1..20), completed stages, best move counts, star ratings,
 * souq coins, sound/haptics toggles, and day/night atmosphere preference.
 */
class SouqProgressStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PlayerProgress {
        val totalLevels = SouqLevels.all.size
        val highestUnlocked = prefs.getInt(KEY_HIGHEST_UNLOCKED, 1).coerceIn(1, totalLevels)
        val lastLevel = prefs.getInt(KEY_LAST_LEVEL, highestUnlocked).coerceIn(1, highestUnlocked)
        val haptics = prefs.getBoolean(KEY_HAPTICS, true)
        val sound = prefs.getBoolean(KEY_SOUND, true)
        val coins = prefs.getInt(KEY_COINS, 30).coerceAtLeast(0)
        val timeName = prefs.getString(KEY_TIME_OF_DAY, TimeOfDay.DAY.name)
        val timeOfDay = TimeOfDay.entries.firstOrNull { it.name == timeName } ?: TimeOfDay.DAY

        val completed = mutableSetOf<Int>()
        val bestMoves = mutableMapOf<Int, Int>()
        val stars = mutableMapOf<Int, Int>()

        for (lvl in 1..totalLevels) {
            if (prefs.getBoolean(keyCompleted(lvl), false)) {
                completed.add(lvl)
            }
            val best = prefs.getInt(keyBestMoves(lvl), -1)
            if (best > 0) {
                bestMoves[lvl] = best
            }
            val star = prefs.getInt(keyStars(lvl), 0)
            if (star > 0) {
                stars[lvl] = star.coerceIn(1, 3)
            }
        }

        return PlayerProgress(
            highestUnlockedLevel = highestUnlocked,
            completedLevels = completed,
            bestMoves = bestMoves,
            stars = stars,
            lastLevel = lastLevel,
            hapticsEnabled = haptics,
            soundEnabled = sound,
            coins = coins,
            timeOfDay = timeOfDay
        )
    }

    fun saveLevelCompletion(
        current: PlayerProgress,
        levelNumber: Int,
        moves: Int,
        earnedStars: Int
    ): LevelCompletionResult {
        val isFirstClear = levelNumber !in current.completedLevels
        val coinsEarned = SouqGameLogic.calculateCoins(earnedStars, isFirstClear)
        val oldBest = current.bestMoves[levelNumber]
        val isNewBest = oldBest == null || moves < oldBest
        val newBest = if (isNewBest) moves else oldBest
        val newStars = maxOf(current.stars[levelNumber] ?: 0, earnedStars)
        val newHighestUnlocked = minOf(
            SouqLevels.all.size,
            maxOf(current.highestUnlockedLevel, levelNumber + 1)
        )
        val newCompleted = current.completedLevels + levelNumber
        val newCoins = current.coins + coinsEarned
        val nextLevel = minOf(SouqLevels.all.size, levelNumber + 1)

        val oldChapter = ChapterId.forLevel(levelNumber)
        val unlockedNewChapter = if (
            isFirstClear &&
            levelNumber == oldChapter.endLevel &&
            oldChapter.order < ChapterId.entries.size
        ) {
            ChapterId.byOrder(oldChapter.order + 1)
        } else {
            null
        }

        prefs.edit()
            .putBoolean(keyCompleted(levelNumber), true)
            .putInt(keyBestMoves(levelNumber), newBest)
            .putInt(keyStars(levelNumber), newStars)
            .putInt(KEY_HIGHEST_UNLOCKED, newHighestUnlocked)
            .putInt(KEY_LAST_LEVEL, nextLevel)
            .putInt(KEY_COINS, newCoins)
            .apply()

        val updated = current.copy(
            highestUnlockedLevel = newHighestUnlocked,
            completedLevels = newCompleted,
            bestMoves = current.bestMoves + (levelNumber to newBest),
            stars = current.stars + (levelNumber to newStars),
            lastLevel = nextLevel,
            coins = newCoins
        )
        return LevelCompletionResult(updated, isNewBest, coinsEarned, unlockedNewChapter)
    }

    fun saveLastLevel(current: PlayerProgress, levelNumber: Int): PlayerProgress {
        val clamped = levelNumber.coerceIn(1, current.highestUnlockedLevel)
        prefs.edit().putInt(KEY_LAST_LEVEL, clamped).apply()
        return current.copy(lastLevel = clamped)
    }

    fun spendCoins(current: PlayerProgress, amount: Int): PlayerProgress {
        val newCoins = (current.coins - amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_COINS, newCoins).apply()
        return current.copy(coins = newCoins)
    }

    fun setTimeOfDay(current: PlayerProgress, timeOfDay: TimeOfDay): PlayerProgress {
        prefs.edit().putString(KEY_TIME_OF_DAY, timeOfDay.name).apply()
        return current.copy(timeOfDay = timeOfDay)
    }

    fun setHapticsEnabled(current: PlayerProgress, enabled: Boolean): PlayerProgress {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        return current.copy(hapticsEnabled = enabled)
    }

    fun setSoundEnabled(current: PlayerProgress, enabled: Boolean): PlayerProgress {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        return current.copy(soundEnabled = enabled)
    }

    data class LevelCompletionResult(
        val progress: PlayerProgress,
        val isNewBest: Boolean,
        val coinsEarned: Int,
        val unlockedNewChapter: ChapterId?
    )

    private fun keyCompleted(level: Int) = "completed_$level"
    private fun keyBestMoves(level: Int) = "best_moves_$level"
    private fun keyStars(level: Int) = "stars_$level"

    companion object {
        private const val PREFS_NAME = "souq_al_tarteeb_progress"
        private const val KEY_HIGHEST_UNLOCKED = "highest_unlocked_level"
        private const val KEY_LAST_LEVEL = "last_level"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_COINS = "souq_coins"
        private const val KEY_TIME_OF_DAY = "time_of_day"
    }
}
