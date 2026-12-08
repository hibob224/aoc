package y2026.day08

import template.Example
import template.Puzzle
import template.solve
import utils.ints

fun main() = solve { Day08() }

class Day08 : Puzzle<String, String>(2026, 8, example = false) {

    override val examples: List<Example<String, String>> = listOf(expect(p1 = "dceacbed", p2 = "edebcaac"))

    override val input = rawInput.lines().let { (seed, start, length) ->
        PasswordConfig(
            seed = seed.split(" ").last(),
            start = start.ints().first(),
            length = length.ints().first(),
        )
    }

    override fun solvePartOne(): String {
        val requiredLength = input.start + input.length
        var seed = input.seed
        var step = 1

        while (seed.length < requiredLength) {
            val next = seed.substring(step - 1, step + step - 1)
            seed += next.reversed()
            step++
        }

        return seed.substring(input.start - 1, input.start + input.length - 1)
    }

    override fun solvePartTwo(): String {
        return ""
    }

    data class PasswordConfig(
        val seed: String,
        val start: Int,
        val length: Int,
    )
}
