package y2026.day04

import template.Example
import template.Puzzle
import template.solve

fun main() = solve { Day04() }

class Day04 : Puzzle<Int, Int>(2026, 4, example = false) {

    override val examples: List<Example<Int, Int>> = listOf(expect(p1 = 16), expect(p2 = 16))

    override val input = rawInput.lines()

    override fun solvePartOne(): Int = input.sumOf(::minimumLength)

    override fun solvePartTwo(): Int = minimumLength(input.joinToString(""))

    private fun minimumLength(barcode: String): Int {
        (1..barcode.length).forEach { length ->
            // Break the barcode up into X-length windows, repeat until we find a window size that passes
            val windows = barcode.windowed(size = length, step = length, partialWindows = true)
            // First window is our candidate that needs to match the rest of the windows
            val cand = windows.first().toCharArray()
            if (
                windows.all { window -> // Compare pattern against all windows
                    window.forEachIndexed { index, ch ->
                        if (cand[index] == '?' && ch != '?') {
                            // Wildcard in pattern and not at barcode index, replace index in pattern
                            cand[index] = ch
                        }
                        if (ch != cand[index] && ch != '?') {
                            // Chars don't match and barcode char isn't a wildcard, not a match
                            return@all false
                        }
                    }
                    true
                }
            ) {
                // It's a match, return length
                return length
            }
        }

        error("Could not find match - $barcode")
    }
}
