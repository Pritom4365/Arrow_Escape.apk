package com.example.util

import com.example.model.GridCell
import com.example.model.PuzzleArrow

object MoveValidator {

    /**
     * Checks whether [arrow] can slide off the board in its pointing [arrow.direction]
     * without colliding with any cell of [otherArrows].
     */
    fun isMoveValid(
        arrow: PuzzleArrow,
        otherArrows: List<PuzzleArrow>,
        rows: Int,
        cols: Int
    ): Boolean {
        // Build quick lookup for occupied cells of all other arrows
        val otherOccupied = HashSet<GridCell>()
        for (other in otherArrows) {
            if (other.id != arrow.id) {
                otherOccupied.addAll(other.path)
            }
        }

        val dir = arrow.direction
        val maxSteps = maxOf(rows, cols) + arrow.length + 2

        for (step in 1..maxSteps) {
            var anyInside = false
            for (cell in arrow.path) {
                val shifted = cell.move(dir, step)
                if (shifted.isInside(rows, cols)) {
                    anyInside = true
                    if (otherOccupied.contains(shifted)) {
                        return false // Collision! Blocked.
                    }
                }
            }
            // If all cells have exited the grid boundaries, move succeeded
            if (!anyInside) {
                return true
            }
        }
        return true
    }

    /**
     * Convenience method checking against full active arrows list.
     */
    fun isMoveValid(
        arrow: PuzzleArrow,
        allArrows: List<PuzzleArrow>,
        rows: Int,
        cols: Int,
        ignoredId: Int = arrow.id
    ): Boolean {
        val others = allArrows.filter { it.id != ignoredId }
        return isMoveValid(arrow, others, rows, cols)
    }

    /**
     * Finds any one arrow that currently has an unblocked path off the board.
     */
    fun findAnyValidArrow(
        allArrows: List<PuzzleArrow>,
        rows: Int,
        cols: Int
    ): PuzzleArrow? {
        for (arrow in allArrows) {
            if (isMoveValid(arrow, allArrows, rows, cols)) {
                return arrow
            }
        }
        return null
    }

    /**
     * Returns all currently valid arrows.
     */
    fun findAllValidArrows(
        allArrows: List<PuzzleArrow>,
        rows: Int,
        cols: Int
    ): List<PuzzleArrow> {
        return allArrows.filter { isMoveValid(it, allArrows, rows, cols) }
    }
}
