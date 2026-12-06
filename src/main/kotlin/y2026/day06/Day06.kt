package y2026.day06

import template.Example
import template.Puzzle
import template.solve
import utils.Point
import utils.bfs
import utils.toGraph

fun main() = solve { Day06() }

class Day06 : Puzzle<Int, String>(2026, 6, example = false) {

    override val examples: List<Example<Int, String>> = listOf(expect(p1 = 6, p2 = "(12, 22)"))

    override val input = rawInput.lines().associate {
        val (a, b) = it.split("-")
        a to b.split(",")
    }.toGraph(directed = false)

    // Corners will have 2 edges
    val corners = input.vertices.filter { input.neighbours(it).size == 2 }
    val cornerBfs = corners.associateWith { bfs(it, input::neighbours) }

    override fun solvePartOne(): Int {
        val test = cornerBfs.values.first()
            .filter { vertice ->
                // The centre will be the only vertice that is the same distance from all 4 corners
                cornerBfs.values.all { it[vertice.key] == vertice.value }
            }

        return test.keys.first().toInt()
    }

    override fun solvePartTwo(): String {
        val origin = corners.first()
        val fromOrigin = cornerBfs.getValue(origin)
        val other = corners.filter { it != origin }.minBy { fromOrigin.getValue(it) }
        val fromOther = cornerBfs.getValue(other)
        val width = fromOrigin.getValue(other)

        // Calculate coordinates of all vertices, relative to 2 corners
        val grid = input.vertices.associateWith { v ->
            val a = fromOrigin.getValue(v)
            val b = fromOther.getValue(v)
            Point((a - b + width) / 2, (a + b - width) / 2)
        }

        // All orientations/flips of the square
        val orientations: List<(Point) -> Point> = listOf(
            { p -> p },
            { p -> Point(-p.y, p.x) },
            { p -> Point(-p.x, -p.y) },
            { p -> Point(p.y, -p.x) },
            { p -> Point(-p.x, p.y) },
            { p -> Point(p.y, p.x) },
            { p -> Point(p.x, -p.y) },
            { p -> Point(-p.y, -p.x) },
        )
        val anchors = if (example) {
            mapOf(
                "1" to Point(11, 20),
                "2" to Point(10, 22),
                "3" to Point(12, 20),
            )
        } else {
            mapOf(
                "1" to Point(47, 30),
                "2" to Point(29, 59),
                "3" to Point(56, 35),
            )
        }

        // Find the orientation/flip that matches our desired anchors
        val (first, target) = anchors.entries.first()
        val fits = orientations
            .map { turn ->
                val shift = target - turn(grid.getValue(first))
                grid.mapValues { (_, p) -> turn(p) + shift }
            }
            .filter { moved -> anchors.all { (v, p) -> moved[v] == p } }
            .distinct()
            .single()

        // Return the desired lights coordinate
        return fits.getValue(if (example) "7" else "2026").toString()
    }
}
