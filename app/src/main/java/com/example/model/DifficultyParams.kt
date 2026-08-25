package com.example.model

import kotlin.math.min

data class DifficultyParams(
    val rows: Int,
    val cols: Int,
    val targetArrowCount: Int,
    val maxBends: Int,
    val label: String
) {
    companion object {
        fun forLevel(level: Int): DifficultyParams {
            val safeLevel = level.coerceAtLeast(1)
            val rows = min(5 + (safeLevel / 40), 9)
            val cols = min(6 + (safeLevel / 30), 10)
            val targetArrowCount = min(5 + (safeLevel / 7), 22)
            val maxBends = min(1 + (safeLevel / 50), 3)

            val label = when {
                safeLevel <= 10 -> "Easy"
                safeLevel <= 50 -> "Normal"
                safeLevel <= 150 -> "Hard"
                else -> "Expert"
            }

            return DifficultyParams(
                rows = rows,
                cols = cols,
                targetArrowCount = targetArrowCount,
                maxBends = maxBends,
                label = label
            )
        }
    }
}
