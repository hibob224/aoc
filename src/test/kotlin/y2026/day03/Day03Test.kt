package y2026.day03

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day03Test : PuzzleTest<Int, Int>() {

    override val puzzle: () -> Puzzle<Int, Int> = { Day03() }

    @Test
    fun `test y2026d03`() {
        runTest(387, 1916)
    }
}
