package y2026.day09

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day09Test : PuzzleTest<Long, Long>() {

    override val puzzle: () -> Puzzle<Long, Long> = { Day09() }

    @Test
    fun `test y2026d09`() {
        runTest(8055099007, 8729634752)
    }
}
