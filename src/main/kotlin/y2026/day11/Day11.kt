package y2026.day11

import template.Example
import template.Puzzle
import template.solve
import java.util.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

fun main() = solve { Day11() }

class Day11 : Puzzle<Long, Long>(2026, 11, example = false) {

    override val examples: List<Example<Long, Long>> = listOf(expect(p1 = 3545, p2 = 40))

    private val inputRegex = """^acc = (-?\d+|acc) ([+-]) (-?\d+|acc)( if (-?\d+|acc) ([<>]) (-?\d+|acc))?$""".toRegex()
    override val input = rawInput
        .lines()
        .map {
            val values = inputRegex.matchEntire(it)!!.groupValues
            val condition = when (values.getOrNull(6)) {
                "<" -> Condition.LessThan(values[7].toLong())
                ">" -> Condition.GreaterThan(values[7].toLong())
                else -> null
            }

            when (values[2]) {
                "-" -> Operation.Sub(values[1].toLong(), condition)
                "+" -> Operation.Add(values[3].toLong(), condition)
                else -> error("Unknown operation")
            }
        }

    override fun solvePartOne(): Long = input.fold(2026) { acc, op -> op(acc) }

    override fun solvePartTwo(): Long {
        // Start with every possible value, each reached by exactly 1 starting value
        val b = 10.0.pow(17).toLong()
        // Each piece is (lo..hi, n): every value in lo..hi is reached by n starting values
        var pieces = listOf(Pair(-b..b, 1L))

        input.forEach { op ->
            val next = mutableListOf<Pair<LongRange, Long>>()
            pieces.forEach { (range, n) ->
                // Split into the part the op applies to and the part it skips
                val (yes, no) = split(range.first..range.last, op.condition)
                if (!yes.isEmpty()) {
                    next += when (op) {
                        // Add shifts the range
                        is Operation.Add -> Pair(yes.first + op.a..yes.last + op.a, n)
                        // Sub flips the range, so the ends swap
                        is Operation.Sub -> Pair(op.a - yes.last..op.a - yes.first, n)
                    }
                }
                if (!no.isEmpty()) {
                    // Skipped part carries over unchanged
                    next += Pair(no.first..no.last, n)
                }
            }
            // Combine overlapping pieces so the list doesn't grow exponentially
            pieces = merge(next)
        }

        // Total number of starting values that end on 2026
        return pieces
            .filter { (range, _) -> 2026 in range }
            .sumOf { it.second }
    }

    // Returns (yes, no): the parts of lo..hi where the condition is true / false (either may be empty)
    private fun split(range: LongRange, condition: Condition?): Pair<LongRange, LongRange> {
        // No condition: the op applies to the whole range
        val c = condition?.a ?: return (range to LongRange.EMPTY)
        return when (condition) {
            is Condition.LessThan -> (range.first..min(range.last, c - 1)) to (max(range.first, c)..range.last)
            is Condition.GreaterThan -> (max(range.first, c + 1)..range.last) to (range.first..min(range.last, c))
        }
    }

    // Rebuilds the pieces as non-overlapping ranges, summing counts where they overlap
    fun merge(pieces: List<Pair<LongRange, Long>>): List<Pair<LongRange, Long>> {
        val events = TreeMap<Long, Long>()
        // Count turns on at lo and off just after hi
        pieces.forEach {(range, n) ->
            events[range.first] = events.getOrDefault(range.first, 0L) + n
            events[range.last + 1] = events.getOrDefault(range.last + 1, 0L) - n
        }

        val result = mutableListOf<Pair<LongRange, Long>>()
        var total = 0L
        val positions = events.keys.sorted()

        // Sweep left to right; each gap between positions has a constant running total
        for (i in 0 until positions.size - 1) {
            total += events[positions[i]]!!
            // Skip gaps that no piece covers
            if (total > 0) {
                result += Pair(positions[i]..<positions[i + 1], total)
            }
        }

        return result
    }

    sealed interface Operation {
        data class Add(val a: Long, override val condition: Condition?) : Operation {
            override fun invoke(acc: Long): Long = if (condition == null || condition(acc)) {
                a + acc
            } else {
                acc
            }
        }
        data class Sub(val a: Long, override val condition: Condition?) : Operation {
            override fun invoke(acc: Long): Long = if (condition == null || condition(acc)) {
                a - acc
            } else {
                acc
            }
        }

        val condition: Condition?
        operator fun invoke(acc: Long): Long
    }

    sealed interface Condition {
        data class LessThan(override val a: Long) : Condition {
            override fun invoke(acc: Long): Boolean = acc < a
        }
        data class GreaterThan(override val a: Long) : Condition {
            override fun invoke(acc: Long): Boolean = acc > a
        }

        val a: Long
        operator fun invoke(acc: Long): Boolean
    }
}
