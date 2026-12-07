package y2026.day07

import template.Example
import template.Puzzle
import template.solve
import utils.Point
import utils.ints

fun main() = solve { Day07() }

class Day07 : Puzzle<Point, Point>(2026, 7, example = false) {

    override val examples: List<Example<Point, Point>> = listOf(expect(p1 = Point(10185, 13797)))

    override val input = rawInput.lines()

    override fun solvePartOne(): Point {
        val points = mutableMapOf<String, Point>()
        val puzzles = mutableMapOf<String, A>()

        input.forEach { line ->
            val id = line.split(" ").first()

            when {
                "is at" in line -> points[id] = line.ints().let { (x, y) -> Point(x, y) }
                "is between" in line -> puzzles[id] = line.split(" ").takeLast(3).let { (a, _, b) -> A.Between(a, b) }
                "from" in line -> {
                    val to = line.split(" ").last()
                    val coords = line.ints()
                    puzzles[id] = A.From(to, Point(coords[0], coords[1]))
                }
            }
        }

        fun getCoord(id: String): Point {
            if (id in points) return points.getValue(id)

            points[id] = when (val puzzle = puzzles.getValue(id)) {
                is A.From -> getCoord(puzzle.from) + puzzle.shift
                is A.Between -> getCoord(puzzle.a).midpoint(getCoord(puzzle.b))
            }

            return points.getValue(id)
        }

        return getCoord("SHOVEL")
    }

    override fun solvePartTwo(): Point {
        return Point(0, 0)
    }

    sealed interface A {
        data class From(val from: String, val shift: Point) : A
        data class Between(val a: String, val b: String) : A
    }
}
