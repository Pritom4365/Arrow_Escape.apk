package com.example.viewmodel

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdStub
import com.example.data.ProgressRepository
import com.example.generator.LevelGenerator
import com.example.model.GameUiState
import com.example.model.PuzzleArrow
import com.example.model.TapRipple
import com.example.util.MoveValidator
import com.example.util.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application.applicationContext)
    val soundManager = SoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var hintJob: Job? = null
    private var shakeJob: Job? = null
    private var slideJob: Job? = null
    private var timerJob: Job? = null

    init {
        // Observe hearts and sound setting from repository
        viewModelScope.launch {
            repository.soundEnabled.collect { enabled ->
                soundManager.isSoundEnabled = enabled
                _uiState.update { it.copy(soundEnabled = enabled) }
            }
        }

        viewModelScope.launch {
            repository.heartsCurrent.collect { h ->
                _uiState.update { it.copy(hearts = h) }
            }
        }

        viewModelScope.launch {
            repository.heartsNextRegenTimestamp.collect { ts ->
                _uiState.update { it.copy(nextRegenTimestamp = ts) }
            }
        }

        startRegenTicker()
    }

    private fun startRegenTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                repository.checkAndApplyHeartRegen(now)

                val state = _uiState.value
                val diff = if (state.nextRegenTimestamp > now && state.hearts < 3) {
                    ((state.nextRegenTimestamp - now) / 1000L).coerceAtLeast(0L)
                } else {
                    0L
                }

                _uiState.update { it.copy(secondsUntilRegen = diff) }
                delay(1000L)
            }
        }
    }

    fun loadLevel(levelNumber: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.checkAndApplyHeartRegen(now)

            val generated = LevelGenerator.generateLevel(levelNumber)
            hintJob?.cancel()
            shakeJob?.cancel()
            slideJob?.cancel()

            _uiState.update {
                it.copy(
                    levelNumber = levelNumber,
                    params = generated.params,
                    activeArrows = generated.arrows,
                    initialArrowCount = generated.arrows.size,
                    clearedCount = 0,
                    moveCount = 0,
                    hintsRemaining = 2,
                    hintedArrowId = null,
                    slidingArrowId = null,
                    slidingProgress = 0f,
                    shakingArrowId = null,
                    isLevelWon = false,
                    showNoHeartsDialog = it.hearts <= 0
                )
            }
        }
    }

    fun onArrowTapped(arrow: PuzzleArrow, tapPosition: Offset) {
        val state = _uiState.value

        // If currently animating or game won, ignore tap
        if (state.slidingArrowId != null || state.isLevelWon) return

        // Register tap ripple for visual feedback
        _uiState.update { it.copy(latestTapRipple = TapRipple(tapPosition)) }
        soundManager.playTap()

        // Check if player has hearts
        if (state.hearts <= 0) {
            _uiState.update { it.copy(showNoHeartsDialog = true) }
            return
        }

        // Validate move
        val isMovable = MoveValidator.isMoveValid(
            arrow = arrow,
            allArrows = state.activeArrows,
            rows = state.params.rows,
            cols = state.params.cols
        )

        if (isMovable) {
            // Unblocked valid move!
            onValidMove(arrow)
        } else {
            // Blocked invalid move!
            onInvalidMove(arrow)
        }
    }

    private fun onValidMove(arrow: PuzzleArrow) {
        soundManager.playSlideOut()
        slideJob?.cancel()
        slideJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    slidingArrowId = arrow.id,
                    slidingProgress = 0f,
                    moveCount = it.moveCount + 1,
                    // If this arrow was the hinted one, clear the hint
                    hintedArrowId = if (it.hintedArrowId == arrow.id) null else it.hintedArrowId
                )
            }

            // Animate slide-out smoothly over 250ms
            val steps = 15
            val stepDelay = 250L / steps
            for (i in 1..steps) {
                delay(stepDelay)
                _uiState.update { it.copy(slidingProgress = i.toFloat() / steps) }
            }

            // Remove arrow from active list
            val remaining = _uiState.value.activeArrows.filter { it.id != arrow.id }
            val newCleared = _uiState.value.clearedCount + 1
            val won = remaining.isEmpty()

            _uiState.update {
                it.copy(
                    activeArrows = remaining,
                    clearedCount = newCleared,
                    slidingArrowId = null,
                    slidingProgress = 0f,
                    isLevelWon = won
                )
            }

            if (won) {
                soundManager.playWin()
                repository.updateLevelCompleted(_uiState.value.levelNumber, _uiState.value.moveCount)
            }
        }
    }

    private fun onInvalidMove(arrow: PuzzleArrow) {
        soundManager.playInvalidMove()
        shakeJob?.cancel()
        shakeJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    shakingArrowId = arrow.id,
                    moveCount = it.moveCount + 1
                )
            }

            // Deduct heart
            val now = System.currentTimeMillis()
            val newHearts = repository.deductHeart(now)

            // Shake oscillation over 300ms
            delay(320L)
            _uiState.update {
                it.copy(
                    shakingArrowId = null,
                    showNoHeartsDialog = newHearts <= 0
                )
            }
        }
    }

    fun useHint() {
        val state = _uiState.value
        if (state.hintsRemaining <= 0) {
            _uiState.update { it.copy(toastMessage = "No hints remaining for this level!") }
            return
        }

        val validArrow = MoveValidator.findAnyValidArrow(
            allArrows = state.activeArrows,
            rows = state.params.rows,
            cols = state.params.cols
        )

        if (validArrow == null) {
            _uiState.update { it.copy(toastMessage = "No moves currently available!") }
            return
        }

        soundManager.playHint()
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    hintsRemaining = it.hintsRemaining - 1,
                    hintedArrowId = validArrow.id
                )
            }

            // Pulse for 2.2 seconds then reset hint indicator
            delay(2200L)
            _uiState.update {
                if (it.hintedArrowId == validArrow.id) {
                    it.copy(hintedArrowId = null)
                } else it
            }
        }
    }

    fun toggleDotGrid() {
        _uiState.update { it.copy(isDotGridVisible = !it.isDotGridVisible) }
    }

    fun dismissNoHeartsDialog() {
        _uiState.update { it.copy(showNoHeartsDialog = false) }
    }

    fun watchRewardedAdForHearts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdWatching = true) }
            AdStub.showRewardedAdForHeart {
                viewModelScope.launch {
                    repository.refillHearts()
                    _uiState.update {
                        it.copy(
                            isAdWatching = false,
                            showNoHeartsDialog = false,
                            hearts = 3
                        )
                    }
                }
            }
        }
    }

    fun clearToastMessage() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        hintJob?.cancel()
        shakeJob?.cancel()
        slideJob?.cancel()
        timerJob?.cancel()
        soundManager.release()
    }
}
