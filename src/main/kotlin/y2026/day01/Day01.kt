package y2026.day01

import template.Puzzle
import template.solve
import utils.product

fun main() = solve { Day01() }

class Day01 : Puzzle<Int, Int>(2026, 1, example = false) {

    override val input = rawInput.lines().map { it.toInt() }

    override fun solvePartOne(): Int {
        return input
            .groupBy { it }
            .toList()
            .sortedBy { it.second.size }
            .takeLast(3)
            .map { it.first }
            .product()
    }

    override fun solvePartTwo(): Int {
        return input
            .groupBy { it }
            .toList()
            .sortedBy { it.second.size }
            .take(3)
            .map { it.first }
            .product()
    }
}
