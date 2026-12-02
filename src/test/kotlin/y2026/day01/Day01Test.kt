package y2026.day01

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day01Test : PuzzleTest<Int, Int>() {

    override val puzzle: () -> Puzzle<Int, Int> = { Day01() }

    @Test
    fun `test y2026d01`() {
        runTest(51261734, 317759715)
    }
}
