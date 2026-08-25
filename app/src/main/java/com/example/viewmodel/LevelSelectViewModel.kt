package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LevelSelectUiState(
    val highestLevelReached: Int = 1,
    val bestMoves: Map<Int, Int> = emptyMap(),
    val hearts: Int = 3
)

class LevelSelectViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(LevelSelectUiState())
    val uiState: StateFlow<LevelSelectUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.highestLevelReached.collect { lvl ->
                _uiState.update { it.copy(highestLevelReached = lvl) }
            }
        }

        viewModelScope.launch {
            repository.perLevelBestMoveCount.collect { map ->
                _uiState.update { it.copy(bestMoves = map) }
            }
        }

        viewModelScope.launch {
            repository.heartsCurrent.collect { h ->
                _uiState.update { it.copy(hearts = h) }
            }
        }
    }
}
