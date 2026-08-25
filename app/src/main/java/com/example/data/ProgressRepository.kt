package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "arrow_escape_prefs")

class ProgressRepository(private val context: Context) {

    private val KEY_HIGHEST_LEVEL = intPreferencesKey("highest_level_reached")
    private val KEY_HEARTS_CURRENT = intPreferencesKey("hearts_current")
    private val KEY_HEARTS_NEXT_REGEN = longPreferencesKey("hearts_next_regen_timestamp")
    private val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    private val KEY_BEST_MOVES = stringPreferencesKey("per_level_best_moves")

    val highestLevelReached: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_HIGHEST_LEVEL] ?: 1
    }

    val heartsCurrent: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_HEARTS_CURRENT] ?: 3
    }

    val heartsNextRegenTimestamp: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[KEY_HEARTS_NEXT_REGEN] ?: 0L
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_SOUND_ENABLED] ?: true
    }

    val perLevelBestMoveCount: Flow<Map<Int, Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_BEST_MOVES] ?: ""
        parseBestMoves(raw)
    }

    suspend fun updateLevelCompleted(level: Int, moves: Int) {
        context.dataStore.edit { prefs ->
            val currentHighest = prefs[KEY_HIGHEST_LEVEL] ?: 1
            if (level >= currentHighest) {
                prefs[KEY_HIGHEST_LEVEL] = level + 1
            }

            val currentRaw = prefs[KEY_BEST_MOVES] ?: ""
            val map = parseBestMoves(currentRaw).toMutableMap()
            val existingBest = map[level]
            if (existingBest == null || moves < existingBest) {
                map[level] = moves
                prefs[KEY_BEST_MOVES] = serializeBestMoves(map)
            }
        }
    }

    suspend fun deductHeart(currentTimeMillis: Long): Int {
        var newHearts = 3
        context.dataStore.edit { prefs ->
            val current = (prefs[KEY_HEARTS_CURRENT] ?: 3).coerceIn(0, 3)
            newHearts = (current - 1).coerceAtLeast(0)
            prefs[KEY_HEARTS_CURRENT] = newHearts

            // If hearts dropped below max and no regen timer is set, set next regen time (15 mins = 900,000 ms)
            if (newHearts < 3) {
                val existingRegen = prefs[KEY_HEARTS_NEXT_REGEN] ?: 0L
                if (existingRegen <= currentTimeMillis) {
                    prefs[KEY_HEARTS_NEXT_REGEN] = currentTimeMillis + REGEN_INTERVAL_MILLIS
                }
            } else {
                prefs[KEY_HEARTS_NEXT_REGEN] = 0L
            }
        }
        return newHearts
    }

    suspend fun refillHearts() {
        context.dataStore.edit { prefs ->
            prefs[KEY_HEARTS_CURRENT] = 3
            prefs[KEY_HEARTS_NEXT_REGEN] = 0L
        }
    }

    suspend fun checkAndApplyHeartRegen(currentTimeMillis: Long): Int {
        var resultHearts = 3
        context.dataStore.edit { prefs ->
            var current = (prefs[KEY_HEARTS_CURRENT] ?: 3).coerceIn(0, 3)
            var regenTime = prefs[KEY_HEARTS_NEXT_REGEN] ?: 0L

            if (current < 3 && regenTime > 0L && currentTimeMillis >= regenTime) {
                val elapsed = currentTimeMillis - regenTime
                val additionalHearts = 1 + (elapsed / REGEN_INTERVAL_MILLIS).toInt()
                current = (current + additionalHearts).coerceAtMost(3)

                if (current < 3) {
                    val remainder = elapsed % REGEN_INTERVAL_MILLIS
                    regenTime = currentTimeMillis + (REGEN_INTERVAL_MILLIS - remainder)
                } else {
                    regenTime = 0L
                }

                prefs[KEY_HEARTS_CURRENT] = current
                prefs[KEY_HEARTS_NEXT_REGEN] = regenTime
            }
            resultHearts = current
        }
        return resultHearts
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SOUND_ENABLED] = enabled
        }
    }

    suspend fun resetProgress() {
        context.dataStore.edit { prefs ->
            prefs[KEY_HIGHEST_LEVEL] = 1
            prefs[KEY_HEARTS_CURRENT] = 3
            prefs[KEY_HEARTS_NEXT_REGEN] = 0L
            prefs[KEY_BEST_MOVES] = ""
        }
    }

    private fun parseBestMoves(raw: String): Map<Int, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",")
            .mapNotNull {
                val parts = it.split(":")
                if (parts.size == 2) {
                    val lvl = parts[0].toIntOrNull()
                    val mvs = parts[1].toIntOrNull()
                    if (lvl != null && mvs != null) lvl to mvs else null
                } else null
            }.toMap()
    }

    private fun serializeBestMoves(map: Map<Int, Int>): String {
        return map.entries.joinToString(",") { "${it.key}:${it.value}" }
    }

    companion object {
        const val REGEN_INTERVAL_MILLIS = 15 * 60 * 1000L // 15 minutes
    }
}
