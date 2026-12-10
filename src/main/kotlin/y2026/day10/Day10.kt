package y2026.day10

import template.Example
import template.Puzzle
import template.solve
import utils.dijkstra
import utils.findAll
import utils.product
import utils.toPointGrid

fun main() = solve { Day10() }

class Day10 : Puzzle<Long, Long>(2026, 10, example = false) {

    override val examples: List<Example<Long, Long>> = listOf(expect(p1 = 48384))

    override val input = rawInput
        .split("\n\n")
        .map { it.split("\n").toPointGrid() }

    override fun solvePartOne(): Long {
        return input.product { grid ->
            grid.findAll('@')
                .sumOf { robotStart ->
                    dijkstra(
                        start = robotStart,
                        isEnd = { grid[it] == 'S' },
                        neighbours = { current ->
                            current.getNeighbours()
                                .filter { grid[it] != '#' }
                                .map { it to 1 }
                        }
                    )!!.cost.toLong()
                }
        }
    }

    override fun solvePartTwo(): Long {
        return 0
    }
}
