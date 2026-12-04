package y2026.day03

import template.Puzzle
import template.solve
import utils.Point
import utils.toPointGrid

fun main() = solve { Day03() }

class Day03 : Puzzle<Int, Int>(2026, 3, example = false) {

    override val input = rawInput.lines().toPointGrid()
    private val trees = input.filterValues { it == '#' }.keys

    override fun solvePartOne(): Int = countSquares { edge -> edge.y == 0 } // Only allow top edges on the same Y - straight squares

    override fun solvePartTwo(): Int = countSquares { edge -> edge.y >= 0 } // Allow rotated squares

    private fun countSquares(allowedEdge: (Point) -> Boolean): Int = trees.sumOf { a ->
        trees.count { b ->
            val edge = b - a // Calc edge length
            val side = edge.rotateCw() // Rotate the edge to find the next corner
            edge.x > 0 && // Treat A as left corner, only look for corners to right
                allowedEdge(edge) &&
                a + side in trees && // Check bottom left corner is a tree
                b + side in trees // Check bottom right corner is a tree
        }
    }
}
