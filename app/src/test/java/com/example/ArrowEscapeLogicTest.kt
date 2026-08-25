package com.example

import com.example.generator.LevelGenerator
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.PuzzleArrow
import com.example.util.MoveValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrowEscapeLogicTest {

    @Test
    fun `deterministic generation produces identical output for same seed`() {
        val level1A = LevelGenerator.generateLevel(1)
        val level1B = LevelGenerator.generateLevel(1)

        assertEquals(level1A.arrows.size, level1B.arrows.size)
        assertEquals(level1A.arrows, level1B.arrows)

        val level42A = LevelGenerator.generateLevel(42)
        val level42B = LevelGenerator.generateLevel(42)
        assertEquals(level42A.arrows, level42B.arrows)
    }

    @Test
    fun `generation scales parameters appropriately across difficulty tiers`() {
        val l1 = LevelGenerator.generateLevel(1)
        val l40 = LevelGenerator.generateLevel(40)
        val l150 = LevelGenerator.generateLevel(150)
        val l500 = LevelGenerator.generateLevel(500)

        assertTrue(l1.arrows.isNotEmpty())
        assertTrue(l40.arrows.isNotEmpty())
        assertTrue(l150.arrows.isNotEmpty())
        assertTrue(l500.arrows.isNotEmpty())

        assertEquals("Hard", l1.params.label)
        assertEquals("Expert", l40.params.label)
        assertEquals("Expert", l150.params.label)
        assertEquals("Expert", l500.params.label)
    }

    @Test
    fun `move validator correctly identifies blocked vs unblocked arrows`() {
        // Arrow 1: at (2, 2) -> (2, 3), pointing RIGHT. Exit is clear to right boundary.
        val arrow1 = PuzzleArrow(
            id = 1,
            path = listOf(GridCell(2, 2), GridCell(2, 3)),
            direction = Direction.RIGHT
        )

        // Arrow 2: at (2, 5) -> (3, 5), pointing DOWN. Sits in front of arrow1 on col 5!
        val arrow2 = PuzzleArrow(
            id = 2,
            path = listOf(GridCell(2, 5), GridCell(3, 5)),
            direction = Direction.DOWN
        )

        val rows = 6
        val cols = 7

        // With arrow2 on board at col 5, arrow1 (moving RIGHT on row 2) will collide with arrow2's cell at (2, 5)
        val isArrow1Blocked = !MoveValidator.isMoveValid(arrow1, listOf(arrow1, arrow2), rows, cols)
        assertTrue("Arrow 1 should be blocked by Arrow 2", isArrow1Blocked)

        // Arrow 2 is pointing DOWN from (3, 5), nothing is below it -> unblocked!
        val isArrow2Valid = MoveValidator.isMoveValid(arrow2, listOf(arrow1, arrow2), rows, cols)
        assertTrue("Arrow 2 should be free to slide DOWN", isArrow2Valid)

        // Once Arrow 2 is removed, Arrow 1 becomes valid
        val isArrow1FreeNow = MoveValidator.isMoveValid(arrow1, listOf(arrow1), rows, cols)
        assertTrue("Arrow 1 should be free when Arrow 2 is removed", isArrow1FreeNow)
    }

    @Test
    fun `generated levels have at least one valid initial move`() {
        for (lvl in 1..20) {
            val level = LevelGenerator.generateLevel(lvl)
            val anyValid = MoveValidator.findAnyValidArrow(level.arrows, level.params.rows, level.params.cols)
            assertNotNull("Level $lvl must have at least one movable arrow", anyValid)
        }
    }
}
