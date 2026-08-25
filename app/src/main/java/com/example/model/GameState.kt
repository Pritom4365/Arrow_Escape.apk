package com.example.model

import androidx.compose.ui.geometry.Offset

data class SlidingArrowState(
    val arrow: PuzzleArrow,
    val progress: Float // 0f to 1f
)

data class TapRipple(
    val position: Offset,
    val id: Long = System.currentTimeMillis()
)

data class GameUiState(
    val levelNumber: Int = 1,
    val params: DifficultyParams = DifficultyParams.forLevel(1),
    val activeArrows: List<PuzzleArrow> = emptyList(),
    val initialArrowCount: Int = 0,
    val clearedCount: Int = 0,
    val moveCount: Int = 0,
    val hintsRemaining: Int = 2,
    val hintedArrowId: Int? = null,
    val slidingArrowId: Int? = null,
    val slidingProgress: Float = 0f,
    val shakingArrowId: Int? = null,
    val isDotGridVisible: Boolean = true,
    val hearts: Int = 3,
    val nextRegenTimestamp: Long = 0L,
    val secondsUntilRegen: Long = 0L,
    val showNoHeartsDialog: Boolean = false,
    val isLevelWon: Boolean = false,
    val latestTapRipple: TapRipple? = null,
    val soundEnabled: Boolean = true,
    val isAdWatching: Boolean = false,
    val toastMessage: String? = null
)
