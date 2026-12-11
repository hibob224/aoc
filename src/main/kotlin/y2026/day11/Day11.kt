package y2026.day11

import template.Example
import template.Puzzle
import template.solve

fun main() = solve { Day11() }

class Day11 : Puzzle<Long, Long>(2026, 11, example = false) {

    override val examples: List<Example<Long, Long>> = listOf(expect(p1 = 3545))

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

    override fun solvePartOne(): Long {
        return input.fold(2026) { acc, op -> op(acc) }
    }

    override fun solvePartTwo(): Long {
        return 0
    }

    sealed interface Operation {
        data class Add(val a: Long, val condition: Condition?) : Operation {
            override fun invoke(acc: Long): Long = if (condition == null || condition(acc)) {
                a + acc
            } else {
                acc
            }
        }
        data class Sub(val a: Long, val condition: Condition?) : Operation {
            override fun invoke(acc: Long): Long = if (condition == null || condition(acc)) {
                a - acc
            } else {
                acc
            }
        }

        operator fun invoke(acc: Long): Long
    }

    sealed interface Condition {
        data class LessThan(val a: Long) : Condition {
            override fun invoke(acc: Long): Boolean = acc < a
        }
        data class GreaterThan(val a: Long) : Condition {
            override fun invoke(acc: Long): Boolean = acc > a
        }

        operator fun invoke(acc: Long): Boolean
    }
}
