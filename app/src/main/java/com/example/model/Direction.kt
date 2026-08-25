package com.example.model

enum class Direction(val dx: Int, val dy: Int, val angleDegrees: Float) {
    UP(dx = 0, dy = -1, angleDegrees = 270f),
    DOWN(dx = 0, dy = 1, angleDegrees = 90f),
    LEFT(dx = -1, dy = 0, angleDegrees = 180f),
    RIGHT(dx = 1, dy = 0, angleDegrees = 0f);

    fun opposite(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }

    fun perpendiculars(): List<Direction> = when (this) {
        UP, DOWN -> listOf(LEFT, RIGHT)
        LEFT, RIGHT -> listOf(UP, DOWN)
    }
}
