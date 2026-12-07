package y2026.day07

import PuzzleTest
import org.junit.jupiter.api.Test
import template.Puzzle
import utils.Point

class Day07Test : PuzzleTest<Point, Point>() {

    override val puzzle: () -> Puzzle<Point, Point> = { Day07() }

    @Test
    fun `test y2026d07`() {
        runTest(Point(16372, 16681), Point(17808, 14704))
    }
}
