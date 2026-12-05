package y2026.day05

import template.Example
import template.Puzzle
import template.solve
import utils.arrangements

fun main() = solve { Day05() }

class Day05 : Puzzle<Int, Int>(2026, 5, example = false) {

    override val examples: List<Example<Int, Int>> = listOf(expect(p1 = 4268, p2 = 35332647))

    override val input = rawInput.split(" ").map(Button::from)

    override fun solvePartOne(): Int {
        return input
            .arrangements(lengths = IntRange(1, 3), allowRepeats = true)
            .map {
                it.fold("0") { acc, button -> button(acc) }
                    .toInt()
            }
            .toSet()
            .sorted()
            .sum()
    }

    override fun solvePartTwo(): Int {
        val foundValues = mutableSetOf<String>()

        fun process(x: String) {
            if (x in foundValues) return // Already seen, we've already followed all possible paths from this value
            foundValues += x
            input.forEach { button ->
                val newValue = button(x)
                if (newValue.length > 4) return@forEach // Disallow more than 4 digits
                process(newValue)
            }
        }

        process("0")

        return foundValues.sumOf { it.toInt() }
    }

    sealed class Button {
        data class Press(val value: String) : Button() {
            override fun invoke(current: String): String = if (current == "0") value else "$current$value"
        }

        data class Mult(val value: String) : Button() {
            override fun invoke(current: String): String = "${current.toInt() * value.toInt()}"
        }

        data class Div(val value: String) : Button() {
            override fun invoke(current: String): String = "${current.toInt() / value.toInt()}"
        }

        data class Replace(val a: String, val b: String) : Button() {
            override fun invoke(current: String): String = current.replace(a, b)
        }

        data object Oct : Button() {
            override fun invoke(current: String): String = current.toInt().toString(8)
        }

        data object Backspace : Button() {
            override fun invoke(current: String): String = current.dropLast(1).ifBlank { "0" }
        }

        abstract operator fun invoke(current: String): String

        companion object {
            fun from(str: String): Button {
                val str = str.drop(1).dropLast(1)
                return when {
                    str == "oct" -> Oct
                    str == "bksp" -> Backspace
                    str.toIntOrNull() != null -> Press(str)
                    str.startsWith("*") -> Mult(str.drop(1))
                    str.startsWith("/") -> Div(str.drop(1))
                    str.contains("->") -> str.split("->").let { (a, b) -> Replace(a, b) }
                    else -> error("Invalid Button")
                }
            }
        }
    }
}
