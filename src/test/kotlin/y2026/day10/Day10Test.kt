package y2026.day10

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day10Test : PuzzleTest<Long, Long>() {

    override val puzzle: () -> Puzzle<Long, Long> = { Day10() }

    @Test
    fun `test y2026d10`() {
        runTest(38536363008, 893501280)
    }
}
