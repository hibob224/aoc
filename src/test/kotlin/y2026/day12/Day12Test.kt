package y2026.day12

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day12Test : PuzzleTest<Long, Long>() {

    override val puzzle: () -> Puzzle<Long, Long> = { Day12() }

    @Test
    fun `test y2026d12`() {
        runTest(809333875420282, 0)
    }
}
