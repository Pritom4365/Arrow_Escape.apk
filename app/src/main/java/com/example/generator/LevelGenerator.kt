package com.example.generator

import com.example.model.DifficultyParams
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.PuzzleArrow
import com.example.util.MoveValidator
import kotlin.math.min
import kotlin.random.Random

data class GeneratedLevel(
    val levelNumber: Int,
    val params: DifficultyParams,
    val arrows: List<PuzzleArrow>
)

object LevelGenerator {

    /**
     * Calculates difficulty scaling parameters for a given level.
     * Ramps up quickly so that by level 15-20 the puzzle is significantly challenging,
     * while keeping reasonable caps and an engaging start from level 1.
     */
    fun calculateDifficultyParams(level: Int): DifficultyParams {
        val safeLevel = level.coerceAtLeast(1)

        // Grid Dimensions:
        // Rows: starts at 7 on L1, reaches max 10 by L10 (dense from the start)
        val rows = min(7 + (safeLevel / 3), 10)

        // Cols: starts at 8 on L1, reaches max 11 by L10
        val cols = min(8 + (safeLevel / 3), 11)

        // Arrow Count:
        // Starts at 16 on Level 1 (highly dense & challenging right from the beginning), scales up to 26
        val targetArrowCount = min(16 + (safeLevel * 4 / 5), 26)

        // Max Bends Per Arrow:
        // Allows 2-3 bends right from Level 1 for intricate maze-like paths
        val maxBends = min(2 + (safeLevel / 5), 4)

        // Difficulty Tier Labels
        val label = when {
            safeLevel <= 5 -> "Hard"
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

    /**
     * Deterministically generates a puzzle level using the Reverse Construction algorithm.
     * Guaranteed solvable by construction.
     */
    fun generateLevel(levelNumber: Int): GeneratedLevel {
        val params = calculateDifficultyParams(levelNumber)
        val random = Random(levelNumber.toLong())

        val rows = params.rows
        val cols = params.cols
        val targetCount = params.targetArrowCount
        val maxBends = params.maxBends

        val occupiedCells = HashSet<GridCell>()
        val placedArrows = ArrayList<PuzzleArrow>()

        var nextArrowId = 1
        var failedAttempts = 0
        val maxAttempts = 120

        while (placedArrows.size < targetCount && failedAttempts < maxAttempts) {
            val directions = Direction.values().toList().shuffled(random)
            var placed = false

            for (dir in directions) {
                // Find all candidate head cells that have a clean exit ray in 'dir'
                val candidateHeads = ArrayList<GridCell>()
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val cell = GridCell(r, c)
                        if (!occupiedCells.contains(cell) && isExitRayClear(cell, dir, occupiedCells, rows, cols)) {
                            candidateHeads.add(cell)
                        }
                    }
                }

                if (candidateHeads.isEmpty()) continue

                candidateHeads.shuffle(random)

                for (head in candidateHeads) {
                    // Decide target length for this arrow (2..5)
                    val targetLength = if (rows >= 7 && cols >= 7 && random.nextFloat() < 0.45f) {
                        random.nextInt(3, 6)
                    } else {
                        random.nextInt(2, 4)
                    }

                    val pathBackwards = buildBackwardPath(
                        head = head,
                        forwardDir = dir,
                        targetLength = targetLength,
                        maxBends = maxBends,
                        occupiedCells = occupiedCells,
                        rows = rows,
                        cols = cols,
                        random = random
                    )

                    if (pathBackwards != null && pathBackwards.size >= 2) {
                        // Ordered from tail to head
                        val path = pathBackwards.reversed()
                        val candidateArrow = PuzzleArrow(
                            id = nextArrowId,
                            path = path,
                            direction = dir
                        )

                        // Verify with MoveValidator against currently placed arrows
                        if (MoveValidator.isMoveValid(candidateArrow, placedArrows, rows, cols)) {
                            placedArrows.add(candidateArrow)
                            occupiedCells.addAll(path)
                            nextArrowId++
                            placed = true
                            break
                        }
                    }
                }

                if (placed) break
            }

            if (!placed) {
                failedAttempts++
            }
        }

        // Guarantee at least 3 arrows on level 1 or any level
        if (placedArrows.size < 3) {
            // Add a simple guaranteed fallback arrow if needed
            for (r in 0 until rows) {
                for (c in 0 until cols - 1) {
                    val c1 = GridCell(r, c)
                    val c2 = GridCell(r, c + 1)
                    if (!occupiedCells.contains(c1) && !occupiedCells.contains(c2)) {
                        val fallback = PuzzleArrow(
                            id = nextArrowId++,
                            path = listOf(c1, c2),
                            direction = Direction.RIGHT
                        )
                        if (MoveValidator.isMoveValid(fallback, placedArrows, rows, cols)) {
                            placedArrows.add(fallback)
                            occupiedCells.add(c1)
                            occupiedCells.add(c2)
                            break
                        }
                    }
                }
                if (placedArrows.size >= 3) break
            }
        }

        return GeneratedLevel(
            levelNumber = levelNumber,
            params = params,
            arrows = placedArrows
        )
    }

    private fun isExitRayClear(
        head: GridCell,
        dir: Direction,
        occupiedCells: Set<GridCell>,
        rows: Int,
        cols: Int
    ): Boolean {
        var curr = head.move(dir)
        while (curr.isInside(rows, cols)) {
            if (occupiedCells.contains(curr)) return false
            curr = curr.move(dir)
        }
        return true
    }

    private fun buildBackwardPath(
        head: GridCell,
        forwardDir: Direction,
        targetLength: Int,
        maxBends: Int,
        occupiedCells: Set<GridCell>,
        rows: Int,
        cols: Int,
        random: Random
    ): List<GridCell>? {
        val path = ArrayList<GridCell>()
        path.add(head)

        var curr = head
        var currBackDir = forwardDir.opposite()
        var bendsUsed = 0

        while (path.size < targetLength) {
            val possibleDirs = ArrayList<Direction>()

            // Option 1: Continue straight backwards
            possibleDirs.add(currBackDir)

            // Option 2: Turn 90 degrees if bends budget allows
            if (bendsUsed < maxBends) {
                val perps = currBackDir.perpendiculars().shuffled(random)
                possibleDirs.addAll(perps)
            }

            var extended = false
            for (nextDir in possibleDirs) {
                val nextCell = curr.move(nextDir)
                if (nextCell.isInside(rows, cols) &&
                    !occupiedCells.contains(nextCell) &&
                    !path.contains(nextCell)
                ) {
                    if (nextDir != currBackDir) {
                        bendsUsed++
                        currBackDir = nextDir
                    }
                    curr = nextCell
                    path.add(curr)
                    extended = true
                    break
                }
            }

            if (!extended) {
                // Cannot extend further; if we have at least 2 cells, we can accept this shorter path
                if (path.size >= 2) return path else return null
            }
        }

        return path
    }
}
