package y2026.day02

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day02Test : PuzzleTest<Int, Int>() {

    override val puzzle: () -> Puzzle<Int, Int> = { Day02() }

    @Test
    fun `test y2026d02`() {
        runTest(3527, 5851)
    }
}
