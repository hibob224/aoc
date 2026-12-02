package y2026.day02

import template.Puzzle
import template.solve

fun main() = solve { Day02() }

class Day02 : Puzzle<Int, Int>(2026, 2, example = false) {

    override val input = rawInput
    private val pattern = "roygbvroygbv"

    override fun solvePartOne(): Int = solveDistance(input)

    override fun solvePartTwo(): Int {
        val rearrangedInput = input
            .toList()
            .sortedByDescending { pattern.indexOf(it.toString(), 1) }
            .joinToString(separator = "")
        return solveDistance(rearrangedInput)
    }

    private fun solveDistance(input: String): Int {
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
}
