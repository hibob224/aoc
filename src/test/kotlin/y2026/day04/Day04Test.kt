package y2026.day04

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day04Test : PuzzleTest<Int, Int>() {

    override val puzzle: () -> Puzzle<Int, Int> = { Day04() }

    @Test
    fun `test y2026d04`() {
        runTest(8048, 1846)
    }
}
