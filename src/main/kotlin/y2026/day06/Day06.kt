package y2026.day06

import template.Example
import template.Puzzle
import template.solve
import utils.bfs
import utils.toGraph

fun main() = solve { Day06() }

class Day06 : Puzzle<Int, Int>(2026, 6, example = true) {

    override val examples: List<Example<Int, Int>> = listOf(expect(p1 = 6))

    override val input = rawInput.lines()

    override fun solvePartOne(): Int {
        val graph = input.associate {
            val (a, b) = it.split("-")
            a to b.split(",")
        }.toGraph(directed = false)

        // Corners will have 2 edges
        val corners = graph.vertices.filter { graph.neighbours(it).size == 2 }
        val bfs = corners.map { bfs(it, graph::neighbours) }
        val test = bfs.first()
            .filter { vertice ->
                // The centre will be the only vertice that is the same distance from all 4 corners
                bfs.all { it[vertice.key] == vertice.value }
            }

        return test.keys.first().toInt()
    }

    override fun solvePartTwo(): Int {
        return 0
    }
}
