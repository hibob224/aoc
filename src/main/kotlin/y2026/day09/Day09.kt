package y2026.day09

import template.Example
import template.Puzzle
import template.solve
import utils.Direction
import utils.Point
import utils.height
import utils.orFalse
import utils.toPointGrid
import utils.width
import kotlin.text.lines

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
        return P2Solver(input).solve().time()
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

    private class P2Solver(private val grid: Map<Point, Tile>) {
        private val width = grid.width
        private val height = grid.height
        private val size = width * height
        // Which positions are part of the circuit (everything but walls), and how many
        private val isCell = BooleanArray(size) { grid[point(it)] != Tile.Wall }
        private val cellCount = isCell.count { it }

        // Convert between a cell index and its grid position; -1 means off the grid
        private fun point(i: Int) = Point(i % width, i / width)
        private fun neighbour(i: Int, direction: Direction): Int {
            val p = point(i) + direction
            return if (p.inBounds(width, height)) p.y * width + p.x else -1
        }

        fun solve(): Map<Point, Tile> {
            val state = State(ByteArray(size * 4), IntArray(size) { if (isCell[it]) it else -1 }, 0)
            val queue = ArrayDeque<Int>()
            // Links touching a wall or leading off the grid can never be used
            for (i in 0..<size) {
                for (d in Direction.entries) {
                    val n = neighbour(i, d)
                    if (!isCell[i] || n == -1 || !isCell[n]) state.edges[i * 4 + d.ordinal] = OFF
                }
            }

            // Fix the links of the pipes already placed: their connections ON, the rest OFF
            for (i in 0..<size) {
                val tile = grid.getValue(point(i))
                if (tile !in Tile.allPipes) continue
                for (d in Direction.entries) {
                    val idx = i * 4 + d.ordinal
                    val want = if (d in tile.connectionPointOffsets) ON else OFF
                    if (state.edges[idx] == UNKNOWN) {
                        set(state, i, d, want, queue)
                    } else if (state.edges[idx] != want) {
                        error("Pipe at ${point(i)} can't connect")
                    }
                }
            }

            // Deduce what we can, then guess for whatever is left
            propogate(state, queue)
            val solved = search(state) ?: error("No loop")
            // Turn each cell's two ON links back into a pipe tile
            return (0..<size).associate { i ->
                val on = Direction.entries.filter { solved.edges[i * 4 + it.ordinal] == ON }
                point(i) to (Tile.allPipes.firstOrNull { it.connectionPointOffsets.toSet() == on.toSet() } ?: Tile.Wall)
            }
        }

        private fun set(state: State, i: Int, d: Direction, value: Byte, queue: ArrayDeque<Int>) {
            val n = neighbour(i, d)
            // An ON link joins two runs of pipe together, or closes the loop
            if (value == ON) {
                val endI = state.pathEnd[i]
                val endN = state.pathEnd[n]
                if (endI == -1 || endN == -1) error("A cell already has 2 connections")
                if (endI == n) {
                    // Loop closed, check the loop fills the whole grid
                    if (state.onCount + 1 != cellCount) error("Not a full circuit")
                } else {
                    // Merge runs: i and n are now mid-run (unless they were lone cells), and the far ends point at each other
                    if (i != endI) state.pathEnd[i] = -1
                    if (n != endN) state.pathEnd[n] = -1
                    state.pathEnd[endI] = endN
                    state.pathEnd[endN] = endI
                    queue += endI
                    queue += endN
                }
                state.onCount++
            }
            // Record the link from both sides, and recheck both cells
            state.edges[i * 4 + d.ordinal] = value
            state.edges[n * 4 + d.opposite.ordinal] = value
            queue += i
            queue += n
        }

        private fun propogate(state: State, queue: ArrayDeque<Int>) {
            while (queue.isNotEmpty()) {
                val i = queue.removeFirst()
                val on = ons(state, i)
                val unknown = unknowns(state, i)
                // Cell fully decided: it must have exactly 2 connections
                if (unknown == 0) {
                    if (on != 2) error("Pipe tile needs 2 connections")
                    continue
                }
                when {
                    // Not enough links left to reach 2 connections
                    on + unknown < 2 -> error("Can't satisfy 2 connections")
                    // Already has 2 → close the rest; or exactly 2 possible → take them all
                    on == 2 || on + unknown == 2 -> {
                        val value = if (on == 2) OFF else ON
                        Direction.entries
                            .filter { state.edges[i * 4 + it.ordinal] == UNKNOWN }
                            .forEach { set(state, i, it, value, queue) }
                    }
                    // A run end must not link straight to its own other end (loop closed too early)
                    on == 1 && state.onCount + 1 != cellCount -> {
                        val other = state.pathEnd[i]
                        Direction.entries
                            .firstOrNull { state.edges[i * 4 + it.ordinal] == UNKNOWN && neighbour(i, it) == other }
                            ?.let { set(state, i, it, OFF, queue) }
                    }
                }
            }
        }

        private fun search(state: State): State? {
            // Done when every cell has been linked into the loop; give up if the grid is split
            if (state.onCount == cellCount) return state
            if (!connected(state)) return null
            // Guess on a run end with the fewest options left
            val cell = (0..<size)
                .filter { isCell[it] && unknowns(state, it) > 0 && ons(state, it) == 1 }
                .minByOrNull { unknowns(state, it) }
                ?: (0..<size).first { isCell[it] && unknowns(state, it) > 0 }
            val dir = Direction.entries.first { state.edges[cell * 4 + it.ordinal] == UNKNOWN }
            // Try ON then OFF on a copy, so a failed guess can just be dropped
            for (value in listOf(ON, OFF)) {
                val next = state.copy()
                val queue = ArrayDeque<Int>()
                try {
                    set(next, cell, dir, value, queue)
                    propogate(next, queue)
                } catch (_: Exception) {
                    continue
                }
                search(next)?.let { return it }
            }

            return null
        }

        private fun connected(state: State): Boolean {
            // Flood fill across every link that isn't OFF and check it reaches every cell
            val start = (0..<size).first { isCell[it] }
            val seen = BooleanArray(size)
            val stack = ArrayDeque(listOf(start))
            seen[start] = true
            var count = 1
            while (stack.isNotEmpty()) {
                val i = stack.removeLast()
                for (d in Direction.entries) {
                    if (state.edges[i * 4 + d.ordinal] == OFF) continue
                    val n = neighbour(i, d)
                    if (!seen[n]) {
                        seen[n] = true
                        count++
                        stack += n
                    }
                }
            }
            return count == cellCount
        }

        private fun ons(state: State, i: Int): Int = (0..3).count { state.edges[i * 4 + it] == ON }
        private fun unknowns(state: State, i: Int): Int = (0..3).count { state.edges[i * 4 + it] == UNKNOWN }

        class State(
            val edges: ByteArray,
            val pathEnd: IntArray,
            var onCount: Int,
        ) {
            fun copy() = State(edges.copyOf(), pathEnd.copyOf(), onCount)
        }

        companion object {
            const val UNKNOWN: Byte = 0
            const val ON: Byte = 1
            const val OFF: Byte = 2
        }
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
