package com.example.model

data class GridCell(
    val row: Int,
    val col: Int
) {
    fun move(dir: Direction, step: Int = 1): GridCell {
        return GridCell(row = row + dir.dy * step, col = col + dir.dx * step)
    }

    fun isInside(rows: Int, cols: Int): Boolean {
        return row in 0 until rows && col in 0 until cols
    }
}
