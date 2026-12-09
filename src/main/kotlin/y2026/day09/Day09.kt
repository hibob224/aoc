package y2026.day09

import template.Example
import template.Puzzle
import template.solve
import utils.Direction
import utils.Point
import utils.orFalse
import utils.toPointGrid

fun main() = solve { Day09() }

class Day09 : Puzzle<Long, Long>(2026, 9, example = false) {

    override val examples: List<Example<Long, Long>> = listOf(
        expect(p1 = 290521, p2 = 662985),
        expect(p1 = 50104),
        expect(p1 = 1853455, p2 = 2663193),
    )

    override val input = rawInput.lines().toPointGrid { _, ch -> Tile.fromChar(ch) }

    override fun solvePartOne(): Long {
        return insertRequired(input).time()
    }

    override fun solvePartTwo(): Long {
        return 0
    }

    private fun insertRequired(grid: Map<Point, Tile>): Map<Point, Tile> {
        val grid = grid.toMutableMap()
        var isFinished = false

        while (!isFinished) {
            isFinished = true
            grid
                .filter { it.value is Tile.Empty }
                .forEach { (point, tile) ->
                    val nonWallNeighbours = tile.connectionPointOffsets.map { point + it }
                    val requiredConnections = nonWallNeighbours
                        .map { it to grid[it] }
                        .filter { it.second in Tile.allPipes }
                        .filter { (p, tile) ->
                            tile
                                ?.connectionPointOffsets
                                ?.map { p + it }
                                ?.any { it == point }
                                .orFalse()
                        }.toMap().keys

                    val eligiblePipes = Tile.allPipes
                        .filter { t ->
                            // Ensure it matches all required points
                            val connectionPoints = t.connectionPointOffsets.map { point + it }
                            requiredConnections.all { it in connectionPoints }
                        }
                        .filter { pipe ->
                            // Ensure all connection points are valid
                            pipe.connectionPointOffsets
                                .map { point + it }
                                .all {
                                    it in nonWallNeighbours &&
                                        grid[it]?.connectionPointOffsets?.any { off ->
                                            (it + off) == point
                                        }.orFalse()
                                }
                        }

                    if (eligiblePipes.size == 1) {
                        grid[point] = eligiblePipes.first()
                        isFinished = false
                    }
                }
        }

        return grid
    }

    private fun Map<Point, Tile>.time(): Long =
        filterValues { it in Tile.allPipes }
            .entries
            .sumOf { (p, t) ->
                val multiplier = 1 + (1000 * p.x) + p.y
                t.value * multiplier
            }

    sealed interface Tile {
        data object Wall : Tile { // #
            override val value: Long
                get() = -1

            override val connectionPointOffsets: List<Direction>
                get() = emptyList()

            override fun toString(): String = "#"
        }

        data object Empty : Tile { // .
            override val value: Long
                get() = -1

            override val connectionPointOffsets: List<Direction> = listOf(Direction.N, Direction.E, Direction.S, Direction.W)

            override fun toString(): String = "."
        }

        data object VerticalPipe : Tile { // |
            override val value: Long
                get() = 2

            override val connectionPointOffsets: List<Direction> = listOf(Direction.N, Direction.S)

            override fun toString(): String = "|"
        }

        data object HorizontalPipe : Tile { // -
            override val value: Long
                get() = 3

            override val connectionPointOffsets: List<Direction> = listOf(Direction.W, Direction.E)

            override fun toString(): String = "-"
        }

        data object TopLeftCorner : Tile { // F
            override val value: Long
                get() = 5

            override val connectionPointOffsets: List<Direction> = listOf(Direction.E, Direction.S)

            override fun toString(): String = "F"
        }

        data object TopRightCorner : Tile { // 7
            override val value: Long
                get() = 7

            override val connectionPointOffsets: List<Direction> = listOf(Direction.S, Direction.W)

            override fun toString(): String = "7"
        }

        data object BottomLeftCorner : Tile { // L
            override val value: Long
                get() = 11

            override val connectionPointOffsets: List<Direction> = listOf(Direction.N, Direction.E)

            override fun toString(): String = "L"
        }

        data object BottomRightCorner : Tile { // J
            override val value: Long
                get() = 13

            override val connectionPointOffsets: List<Direction> = listOf(Direction.N, Direction.W)

            override fun toString(): String = "J"
        }

        val value: Long
        val connectionPointOffsets: List<Direction>

        companion object {
            val allPipes = listOf(VerticalPipe, HorizontalPipe, TopLeftCorner, TopRightCorner, BottomLeftCorner, BottomRightCorner)

            fun fromChar(ch: Char): Tile = when (ch) {
                '#' -> Wall
                '.' -> Empty
                '|' -> VerticalPipe
                '-' -> HorizontalPipe
                'F' -> TopLeftCorner
                '7' -> TopRightCorner
                'L' -> BottomLeftCorner
                'J' -> BottomRightCorner
                else -> error("Unknown character: $ch")
            }
        }
    }
}
