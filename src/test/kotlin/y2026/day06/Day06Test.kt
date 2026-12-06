package y2026.day06

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day06Test : PuzzleTest<Int, Int>() {

    override val puzzle: () -> Puzzle<Int, Int> = { Day06() }

    @Test
    fun `test y2026d06`() {
        runTest(596, 0)
    }
}
