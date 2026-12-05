package y2026.day05

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day05Test : PuzzleTest<Int, Int>() {

    override val puzzle: () -> Puzzle<Int, Int> = { Day05() }

    @Test
    fun `test y2026d05`() {
        runTest(21665, 40020712)
    }
}
