package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SouqViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = SouqProgressStore(application.applicationContext)
    private val soundManager = SouqSoundManager()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var moveAnimJob: Job? = null
    private var moodResetJob: Job? = null
    private var eventCounter = 0L

    init {
        val loaded = progressStore.load()
        soundManager.setEnabled(loaded.soundEnabled)
        _uiState.update {
            it.copy(
                progress = loaded,
                currentLevelNumber = loaded.lastLevel.coerceIn(1, loaded.highestUnlockedLevel)
            )
        }
    }

    fun openHome() {
        soundManager.play(SouqSoundManager.SouqSound.BUTTON)
        cancelPendingJobs()
        _uiState.update {
            it.copy(
                screen = GameScreen.HOME,
                selectedShelfIndex = null,
                hintPair = null,
                activeMove = null,
                vendorMood = VendorMood.IDLE,
                vendorMessageResId = R.string.vendor_home_greeting
            )
        }
    }

    fun openLevels() {
        soundManager.play(SouqSoundManager.SouqSound.BUTTON)
        cancelPendingJobs()
        _uiState.update {
            it.copy(
                screen = GameScreen.LEVELS,
                selectedShelfIndex = null,
                hintPair = null,
                activeMove = null
            )
        }
    }

    fun startContinueGame() {
        val target = _uiState.value.progress.lastLevel
            .coerceIn(1, _uiState.value.progress.highestUnlockedLevel)
        startLevel(target)
    }

    fun startLevel(levelNumber: Int) {
        soundManager.play(SouqSoundManager.SouqSound.BUTTON)
        val currentProgress = _uiState.value.progress
        val allowed = levelNumber.coerceIn(1, currentProgress.highestUnlockedLevel)
        val level = SouqLevels.byNumber(allowed)
        val updatedProgress = progressStore.saveLastLevel(currentProgress, allowed)
        cancelPendingJobs()
        _uiState.update {
            it.copy(
                screen = GameScreen.GAME,
                currentLevelNumber = allowed,
                shelves = level.shelves,
                selectedShelfIndex = null,
                hintPair = null,
                moveCount = 0,
                undoStack = emptyList(),
                isWon = false,
                earnedStars = 0,
                coinsEarnedOnWin = 0,
                chapterJustUnlocked = null,
                isNewBest = false,
                vendorMood = VendorMood.IDLE,
                vendorMessageResId = R.string.vendor_idle_1,
                activeMove = null,
                invalidShelfIndex = null,
                recentlyCompletedShelf = null,
                progress = updatedProgress
            )
        }
    }

    fun restartLevel() {
        soundManager.play(SouqSoundManager.SouqSound.RESTART)
        val level = SouqLevels.byNumber(_uiState.value.currentLevelNumber)
        cancelPendingJobs()
        _uiState.update {
            it.copy(
                shelves = level.shelves,
                selectedShelfIndex = null,
                hintPair = null,
                moveCount = 0,
                undoStack = emptyList(),
                isWon = false,
                earnedStars = 0,
                coinsEarnedOnWin = 0,
                chapterJustUnlocked = null,
                isNewBest = false,
                vendorMood = VendorMood.IDLE,
                vendorMessageResId = R.string.vendor_restart,
                activeMove = null,
                invalidShelfIndex = null,
                recentlyCompletedShelf = null
            )
        }
        scheduleMoodReset(1600L, R.string.vendor_idle_2)
    }

    fun undoMove() {
        val state = _uiState.value
        if (!state.canUndo) return
        soundManager.play(SouqSoundManager.SouqSound.UNDO)
        moveAnimJob?.cancel()
        val previous = state.undoStack.last()
        _uiState.update {
            it.copy(
                shelves = previous,
                undoStack = it.undoStack.dropLast(1),
                moveCount = maxOf(0, it.moveCount - 1),
                selectedShelfIndex = null,
                hintPair = null,
                activeMove = null,
                invalidShelfIndex = null,
                recentlyCompletedShelf = null,
                vendorMood = VendorMood.IDLE,
                vendorMessageResId = R.string.vendor_undo
            )
        }
        scheduleMoodReset(1500L, R.string.vendor_idle_1)
    }

    fun useHint() {
        val state = _uiState.value
        if (state.isWon || state.screen != GameScreen.GAME || state.activeMove != null) return

        val suggested = SouqGameLogic.findBestHintMove(state.shelves)
        if (suggested == null) {
            soundManager.play(SouqSoundManager.SouqSound.INVALID)
            _uiState.update {
                it.copy(
                    vendorMood = VendorMood.CONFUSED,
                    vendorMessageResId = R.string.vendor_no_hint
                )
            }
            scheduleMoodReset(1800L, R.string.vendor_idle_1)
            return
        }

        // Gentle player-friendly economy: costs coins only if player has enough, otherwise free so they never get stuck!
        val updatedProgress = if (state.progress.coins >= HINT_COST_COINS) {
            progressStore.spendCoins(state.progress, HINT_COST_COINS)
        } else {
            state.progress
        }

        soundManager.play(SouqSoundManager.SouqSound.SELECT)
        _uiState.update {
            it.copy(
                hintPair = suggested,
                selectedShelfIndex = suggested.first,
                progress = updatedProgress,
                vendorMood = VendorMood.THINKING,
                vendorMessageResId = R.string.vendor_hint
            )
        }
    }

    fun nextLevel() {
        val next = _uiState.value.currentLevelNumber + 1
        if (next <= SouqLevels.all.size) {
            startLevel(next)
        } else {
            openLevels()
        }
    }

    fun toggleHaptics() {
        val current = _uiState.value.progress
        val updated = progressStore.setHapticsEnabled(current, !current.hapticsEnabled)
        _uiState.update { it.copy(progress = updated) }
    }

    fun toggleSound() {
        val current = _uiState.value.progress
        val newEnabled = !current.soundEnabled
        val updated = progressStore.setSoundEnabled(current, newEnabled)
        soundManager.setEnabled(newEnabled)
        if (newEnabled) {
            soundManager.play(SouqSoundManager.SouqSound.BUTTON)
        }
        _uiState.update { it.copy(progress = updated) }
    }

    fun toggleTimeOfDay() {
        val current = _uiState.value.progress
        val nextTime = if (current.timeOfDay == TimeOfDay.DAY) TimeOfDay.NIGHT else TimeOfDay.DAY
        val updated = progressStore.setTimeOfDay(current, nextTime)
        soundManager.play(SouqSoundManager.SouqSound.BUTTON)
        _uiState.update { state ->
            state.copy(
                progress = updated,
                vendorMessageResId = if (state.screen == GameScreen.GAME) {
                    if (nextTime == TimeOfDay.NIGHT) R.string.vendor_night else R.string.vendor_day
                } else {
                    state.vendorMessageResId
                }
            )
        }
        if (_uiState.value.screen == GameScreen.GAME) {
            scheduleMoodReset(1900L, R.string.vendor_idle_1)
        }
    }

    fun onShelfTapped(shelfIndex: Int): TapFeedback {
        val state = _uiState.value
        if (state.isWon || state.screen != GameScreen.GAME) return TapFeedback.NONE
        if (shelfIndex !in state.shelves.indices) return TapFeedback.NONE
        if (state.activeMove != null) return TapFeedback.NONE

        val currentSelected = state.selectedShelfIndex
        val tappedShelf = state.shelves[shelfIndex]

        if (currentSelected == null) {
            return if (tappedShelf.isEmpty() || SouqGameLogic.isShelfComplete(tappedShelf)) {
                soundManager.play(SouqSoundManager.SouqSound.INVALID)
                pulseInvalid(shelfIndex, R.string.vendor_idle_2)
                TapFeedback.INVALID
            } else {
                soundManager.play(SouqSoundManager.SouqSound.SELECT)
                _uiState.update {
                    it.copy(
                        selectedShelfIndex = shelfIndex,
                        hintPair = null,
                        vendorMood = VendorMood.THINKING,
                        vendorMessageResId = R.string.vendor_selected
                    )
                }
                TapFeedback.SELECT
            }
        }

        if (currentSelected == shelfIndex) {
            soundManager.play(SouqSoundManager.SouqSound.DESELECT)
            _uiState.update {
                it.copy(
                    selectedShelfIndex = null,
                    hintPair = null,
                    vendorMood = VendorMood.IDLE,
                    vendorMessageResId = R.string.vendor_idle_1
                )
            }
            return TapFeedback.SELECT
        }

        if (SouqGameLogic.canMove(state.shelves, currentSelected, shelfIndex)) {
            val movedItem = state.shelves[currentSelected].last()
            val fromSlot = state.shelves[currentSelected].lastIndex
            val toSlot = state.shelves[shelfIndex].size
            val nextShelves = SouqGameLogic.applyMove(state.shelves, currentSelected, shelfIndex)
            val completedNow = SouqGameLogic.isShelfComplete(nextShelves[shelfIndex])
            val wonNow = SouqGameLogic.isWon(nextShelves)
            val newMoveCount = state.moveCount + 1
            val animId = ++eventCounter

            soundManager.play(SouqSoundManager.SouqSound.MOVE)

            _uiState.update {
                it.copy(
                    shelves = nextShelves,
                    undoStack = it.undoStack + listOf(state.shelves),
                    moveCount = newMoveCount,
                    selectedShelfIndex = null,
                    hintPair = null,
                    activeMove = ActiveMoveAnimation(
                        id = animId,
                        item = movedItem,
                        fromShelf = currentSelected,
                        fromSlot = fromSlot,
                        toShelf = shelfIndex,
                        toSlot = toSlot
                    ),
                    invalidShelfIndex = null,
                    vendorMood = when {
                        wonNow -> VendorMood.VICTORY
                        completedNow -> VendorMood.PROUD
                        else -> VendorMood.HAPPY
                    },
                    vendorMessageResId = when {
                        wonNow -> R.string.vendor_win
                        completedNow -> R.string.vendor_shelf_done
                        else -> R.string.vendor_moved
                    }
                )
            }

            moveAnimJob?.cancel()
            moveAnimJob = viewModelScope.launch {
                delay(MOVE_ANIM_DURATION_MS)
                if (wonNow) {
                    soundManager.play(SouqSoundManager.SouqSound.WIN)
                    val level = SouqLevels.byNumber(state.currentLevelNumber)
                    val earnedStars = SouqGameLogic.calculateStars(newMoveCount, level.targetMoves)
                    val result = progressStore.saveLevelCompletion(
                        current = _uiState.value.progress,
                        levelNumber = state.currentLevelNumber,
                        moves = newMoveCount,
                        earnedStars = earnedStars
                    )
                    _uiState.update {
                        it.copy(
                            activeMove = null,
                            isWon = true,
                            earnedStars = earnedStars,
                            coinsEarnedOnWin = result.coinsEarned,
                            chapterJustUnlocked = result.unlockedNewChapter,
                            isNewBest = result.isNewBest,
                            recentlyCompletedShelf = shelfIndex,
                            completionPulseId = ++eventCounter,
                            vendorMood = VendorMood.VICTORY,
                            vendorMessageResId = R.string.vendor_win,
                            progress = result.progress
                        )
                    }
                } else {
                    if (completedNow) {
                        soundManager.play(SouqSoundManager.SouqSound.SHELF_COMPLETE)
                    }
                    _uiState.update {
                        it.copy(
                            activeMove = null,
                            recentlyCompletedShelf = if (completedNow) shelfIndex else it.recentlyCompletedShelf,
                            completionPulseId = if (completedNow) ++eventCounter else it.completionPulseId
                        )
                    }
                    scheduleMoodReset(1600L, R.string.vendor_idle_1)
                }
            }

            return if (wonNow) TapFeedback.WIN else if (completedNow) TapFeedback.COMPLETE else TapFeedback.MOVE
        }

        soundManager.play(SouqSoundManager.SouqSound.INVALID)
        pulseInvalid(shelfIndex, R.string.vendor_invalid)
        return TapFeedback.INVALID
    }

    private fun pulseInvalid(shelfIndex: Int, messageRes: Int) {
        val pulseId = ++eventCounter
        _uiState.update {
            it.copy(
                invalidShelfIndex = shelfIndex,
                invalidPulseId = pulseId,
                vendorMood = VendorMood.CONFUSED,
                vendorMessageResId = messageRes
            )
        }
        moodResetJob?.cancel()
        moodResetJob = viewModelScope.launch {
            delay(500L)
            _uiState.update {
                if (it.invalidPulseId == pulseId) it.copy(invalidShelfIndex = null) else it
            }
            delay(900L)
            _uiState.update {
                if (!it.isWon && it.selectedShelfIndex == null) {
                    it.copy(vendorMood = VendorMood.IDLE, vendorMessageResId = R.string.vendor_idle_1)
                } else if (!it.isWon && it.selectedShelfIndex != null) {
                    it.copy(vendorMood = VendorMood.THINKING, vendorMessageResId = R.string.vendor_selected)
                } else {
                    it
                }
            }
        }
    }

    private fun scheduleMoodReset(delayMs: Long, messageRes: Int) {
        moodResetJob?.cancel()
        moodResetJob = viewModelScope.launch {
            delay(delayMs)
            _uiState.update {
                if (!it.isWon && it.selectedShelfIndex == null) {
                    it.copy(vendorMood = VendorMood.IDLE, vendorMessageResId = messageRes)
                } else {
                    it
                }
            }
        }
    }

    private fun cancelPendingJobs() {
        moveAnimJob?.cancel()
        moodResetJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelPendingJobs()
        soundManager.release()
    }

    enum class TapFeedback {
        NONE, SELECT, MOVE, COMPLETE, INVALID, WIN
    }

    companion object {
        const val MOVE_ANIM_DURATION_MS = 270L
    }
}
