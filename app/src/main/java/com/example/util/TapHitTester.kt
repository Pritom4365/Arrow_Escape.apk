package com.example.util

import com.example.model.GridCell
import com.example.model.PuzzleArrow
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

object TapHitTester {

    /**
     * Hit tests a tap (x, y) against active arrows on the grid.
     * Returns the clicked PuzzleArrow or null if no arrow was close enough.
     */
    fun findClickedArrow(
        tapX: Float,
        tapY: Float,
        arrows: List<PuzzleArrow>,
        gridLeft: Float,
        gridTop: Float,
        cellSize: Float
    ): PuzzleArrow? {
        val tolerance = cellSize * 0.48f
        var bestArrow: PuzzleArrow? = null
        var minDistance = Float.MAX_VALUE

        for (arrow in arrows) {
            val dist = distanceToArrow(tapX, tapY, arrow, gridLeft, gridTop, cellSize)
            if (dist <= tolerance && dist < minDistance) {
                minDistance = dist
                bestArrow = arrow
            }
        }

        return bestArrow
    }

    fun cellCenter(
        cell: GridCell,
        gridLeft: Float,
        gridTop: Float,
        cellSize: Float
    ): Pair<Float, Float> {
        val cx = gridLeft + cell.col * cellSize + cellSize / 2f
        val cy = gridTop + cell.row * cellSize + cellSize / 2f
        return Pair(cx, cy)
    }

    private fun distanceToArrow(
        px: Float,
        py: Float,
        arrow: PuzzleArrow,
        gridLeft: Float,
        gridTop: Float,
        cellSize: Float
    ): Float {
        var minD = Float.MAX_VALUE
        val path = arrow.path

        for (i in 0 until path.size - 1) {
            val (x1, y1) = cellCenter(path[i], gridLeft, gridTop, cellSize)
            val (x2, y2) = cellCenter(path[i + 1], gridLeft, gridTop, cellSize)
            val d = distanceToSegment(px, py, x1, y1, x2, y2)
            if (d < minD) minD = d
        }

        return minD
    }

    private fun distanceToSegment(
        px: Float,
        py: Float,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float
    ): Float {
        val l2 = (x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1)
        if (l2 == 0f) return hypot(px - x1, py - y1)

        val t = max(0f, min(1f, ((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / l2))
        val projX = x1 + t * (x2 - x1)
        val projY = y1 + t * (y2 - y1)
        return hypot(px - projX, py - projY)
    }
}
