package y2026.day01

import template.Puzzle
import template.solve
import utils.product

fun main() = solve { Day01() }

class Day01 : Puzzle<Int, Int>(2026, 1, example = false) {

    override val input = rawInput
        .lines()
        .map { it.toInt() }
        .groupBy { it }
        .toList()
        .sortedBy { it.second.size }

    override fun solvePartOne(): Int {
        return input
            .takeLast(3)
            .map { it.first }
            .product()
    }

    override fun solvePartTwo(): Int {
        return input
            .take(3)
            .map { it.first }
            .product()
    }
}
