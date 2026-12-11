package y2026.day11

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day11Test : PuzzleTest<Long, Long>() {

    override val puzzle: () -> Puzzle<Long, Long> = { Day11() }

    @Test
    fun `test y2026d11`() {
        runTest(72868401, 164736385483806)
    }
}
