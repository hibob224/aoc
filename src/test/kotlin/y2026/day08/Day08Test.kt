package y2026.day08

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle

class Day08Test : PuzzleTest<String, String>() {

    override val puzzle: () -> Puzzle<String, String> = { Day08() }

    @Test
    fun `test y2026d08`() {
        runTest("kmtfcdmtqtqwcdmk", "cftmkfqwmdcmkfqw")
    }
}
