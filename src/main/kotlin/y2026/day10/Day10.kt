package y2026.day10

import template.Example
import template.Puzzle
import template.solve
import utils.*

fun main() = solve { Day10() }

class Day10 : Puzzle<Long, Long>(2026, 10, example = false) {

    override val examples: List<Example<Long, Long>> = listOf(expect(p1 = 48384, p2 = 0))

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
        return input.product { grid ->
            val endState = grid.findAll('S')
            val robots = grid.findAll('@')

            val distToS: Map<Point, Int> = endState
                .map { s -> bfs(s) { p -> p.getNeighbours().filter { grid[it] != '#' } } }
                .reduce { a, b -> a + b }

            aStar(
                start = robots,
                isEnd = { it == endState },
                heuristic = { positions -> positions.maxOf { distToS.getValue(it) } },
                neighbours = { positions ->
                    Direction.entries.map { d ->
                        positions.map { p ->
                            val n = p + d
                            if (grid[n] == '#') p else n
                        }.toSet() to 1
                    }
                }
            )!!.cost.toLong()
        }
    }
}
