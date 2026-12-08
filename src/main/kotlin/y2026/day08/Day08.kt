package y2026.day08

import template.Example
import template.Puzzle
import template.solve
import utils.longs
import java.lang.Math.floorDiv
import kotlin.math.sqrt

fun main() = solve { Day08() }

class Day08 : Puzzle<String, String>(2026, 8, example = false) {

    override val examples: List<Example<String, String>> = listOf(expect(p1 = "dceacbed", p2 = "edebcaac"))

    override val input = rawInput.lines().let { (seed, start, length) ->
        PasswordConfig(
            seed = seed.split(" ").last(),
            start = start.longs().first(),
            length = length.longs().first(),
        )
    }

    override fun solvePartOne(): String = solve()

    override fun solvePartTwo(): String = solve(input.copy(start = input.start + 100_000_000_000_000))

    /**
     * 100,000,000,000,060
     * Assuming that:
     * • SL = seed length
     * • a password letter is at index i of the long string
     * • at step n, the string was extended by a group of letters
     * • the password letter was at position k in this group
     * • it was copied over from earlier index j
     * We have these formulas:
     * • n = (1 + isqrt(8(i - SL) + 1)) // 2
     * • K = 1 - SL - n(n - 1)/2
     * • j = 2n - 2 - k
     */
    private fun solve(config: PasswordConfig = input): String {
        return (config.start.dec()..<config.start.dec() + config.length)
            .map {
                var index = it
                while (index >= config.seed.length) {
                    val n = floorDiv(1 + sqrt((8L * (index - config.seed.length) + 1L).toDouble()).toLong(), 2)
                    val k = index - config.seed.length - n * (n - 1) / 2
                    val j = 2 * n - 2 - k
                    index = j
                }
                input.seed[index.toInt()]
            }.joinToString("")
    }

    data class PasswordConfig(
        val seed: String,
        val start: Long,
        val length: Long,
    )
}
