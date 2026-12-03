package y2026.day03

import template.Puzzle
import template.solve
import utils.Point
import utils.combinations
import utils.toPointGrid
import kotlin.math.absoluteValue

fun main() = solve { Day03() }

class Day03 : Puzzle<Int, Int>(2026, 3, example = false) {

    override val input = rawInput.lines().toPointGrid()
    private val trees = input.filterValues { it == '#' }.keys

    override fun solvePartOne(): Int {
        var squareCount = 0
        trees.forEach { topLeft ->
            val topRightCand = trees.filter { it.y == topLeft.y && it.x > topLeft.x }
            topRightCand.forEach { trc ->
                val edgeLength = trc.x - topLeft.x
                val bottomLeftCand = Point(topLeft.x, topLeft.y + edgeLength)
                val bottomRightCand = Point(trc.x, topLeft.y + edgeLength)
                if (bottomLeftCand in trees && bottomRightCand in trees) {
                    squareCount++
                }
            }
        }
        return squareCount
    }

    override fun solvePartTwo(): Int {
        var squareCount = 0
        trees.forEach { topLeft ->
            val topRightCand = trees.filter { it.x > topLeft.x }

            topRightCand.forEach { trc ->
                val dx = (trc.x - topLeft.x).absoluteValue
                val dy = (trc.y - topLeft.y).absoluteValue
                val yDown = topLeft.y < trc.y
                val perpendicular = if (yDown) Point(-dy, dx) else Point(dy, -dx)
                val blc = topLeft + perpendicular
                val brc = trc + perpendicular
                val points = listOf(topLeft, trc, brc, blc)
                if (points.isSquare() && blc in trees && brc in trees) {
                    squareCount++
                }
            }
        }
        return squareCount
    }

    private fun List<Point>.isSquare(): Boolean {
        val dist = take(4)
            .combinations(2)
            .map { (a, b) -> a.manhattan(b) }
            .sorted()
            .toList()
        // 4 sides need to be equal (4 smallest values) and the 2 diagonals (2 largest)
        return dist.take(4).toSet().size == 1 && dist.takeLast(2).toSet().size == 1
    }
}
