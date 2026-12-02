package y2026.day02

import template.Puzzle
import template.solve

fun main() = solve { Day01() }

class Day01 : Puzzle<Int, Int>(2026, 2, example = false) {

    override val input = rawInput
    private val pattern = "roygbvroygbv"

    override fun solvePartOne(): Int {
        var currentChar = 'r'
        var currentSum = 0

        input.forEach { nextChar ->
            val ind = pattern.indexOf(currentChar)
            val nextInd = pattern.indexOf(nextChar, ind + 1)
            currentSum += nextInd - ind
            currentChar = nextChar
        }

        return currentSum
    }

    override fun solvePartTwo(): Int {
        return 0
    }
}
