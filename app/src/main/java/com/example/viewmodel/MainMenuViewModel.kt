package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdStub
import com.example.data.ProgressRepository
import com.example.util.SoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainMenuUiState(
    val highestLevelReached: Int = 1,
    val hearts: Int = 3,
    val secondsUntilRegen: Long = 0L,
    val soundEnabled: Boolean = true,
    val showNoHeartsDialog: Boolean = false,
    val isAdWatching: Boolean = false
)

class MainMenuViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(application.applicationContext)
    val soundManager = SoundManager(application.applicationContext)

    private val _uiState = MutableStateFlow(MainMenuUiState())
    val uiState: StateFlow<MainMenuUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.highestLevelReached.collect { lvl ->
                _uiState.update { it.copy(highestLevelReached = lvl) }
            }
        }

        viewModelScope.launch {
            repository.heartsCurrent.collect { h ->
                _uiState.update { it.copy(hearts = h) }
            }
        }

        viewModelScope.launch {
            repository.soundEnabled.collect { snd ->
                soundManager.isSoundEnabled = snd
                _uiState.update { it.copy(soundEnabled = snd) }
            }
        }

        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                repository.checkAndApplyHeartRegen(now)
                delay(1000L)
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
        }
    }

    fun watchRewardedAdForHearts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAdWatching = true) }
            AdStub.showRewardedAdForHeart {
                viewModelScope.launch {
                    repository.refillHearts()
                    _uiState.update { it.copy(isAdWatching = false, showNoHeartsDialog = false, hearts = 3) }
                }
            }
        }
    }

    fun dismissNoHeartsDialog() {
        _uiState.update { it.copy(showNoHeartsDialog = false) }
    }

    fun showNoHeartsDialog() {
        _uiState.update { it.copy(showNoHeartsDialog = true) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundManager.release()
    }
}
