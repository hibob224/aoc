package y2026.day12

import template.Example
import template.Puzzle
import template.solve
import utils.Direction
import utils.Point
import utils.bfs
import utils.dijkstraAllLong
import utils.toPointGrid
import kotlin.text.lines

fun main() = solve { Day12() }

/** For each live door on a block's edge, the steps to each other door reachable inside the block. */
private typealias Block = Map<Day12.Door, Map<Day12.Door, Long>>

/**
 * Every room has a single door in the middle of each wall, so a room (or a whole expanded block of rooms) can be
 * boiled down to the doors on its outer edge and the walking distance between each pair of them. A block one level
 * up is a grid of these, joined wherever two doors line up, so we build it with a Dijkstra over the sub-blocks'
 * doors. Doors that don't lead anywhere inside their block are dropped, which keeps every block tiny (4 doors).
 */
class Day12 : Puzzle<Long, Long>(2026, 12, example = false) {

    override val examples: List<Example<Long, Long>> = listOf(expect(p1 = 19472200))

    private val headerRegex = """^Room "(.)":$""".toRegex()
    override val input: Map<Char, Room> = rawInput
        .split("\n\n\n")
        .map { chunk ->
            val (header, recursive, mundane) = chunk.trim().split("\n\n")
            val name = headerRegex.matchEntire(header)!!.groupValues[1].single()
            Room(name, recursive.lines(), mundane.lines())
        }
        .associateBy { it.name }

    /** [recursive] is the grid of room names; [mundane] is the grid of walls (#) and empty space (.). */
    data class Room(val name: Char, val recursive: List<String>, val mundane: List<String>)

    /** A door on the [side] wall of a block, [index] rooms along that wall (counted left to right or top to bottom). */
    data class Door(val side: Direction, val index: Long)

    /** A door of the sub-block at [cell] in a template. */
    data class Node(val cell: Point, val door: Door)

    private val size = input.values.first().mundane.size

    override fun solvePartOne(): Long {
        // The initial map is already one level (T's template), plus eight expansions
        val blocks = (1..9).fold(input.mapValues { mundaneBlock(it.value) }) { blocks, level ->
            val doorsPerSide = pow(size, level - 1)
            input.mapValues { expand(it.value, blocks, doorsPerSide) }
        }
        return blocks.getValue('T')
            .filterKeys { it.side == Direction.W }
            .values
            .minOf { reachable -> reachable.filterKeys { it.side == Direction.E }.values.minOrNull() ?: Long.MAX_VALUE }
    }

    override fun solvePartTwo(): Long {
        return 0
    }

    private fun mundaneBlock(room: Room): Block {
        val grid = room.mundane.toPointGrid()
        val mid = size / 2
        val doors = mapOf(
            Door(Direction.N, 0) to Point(mid, 0),
            Door(Direction.E, 0) to Point(size - 1, mid),
            Door(Direction.S, 0) to Point(mid, size - 1),
            Door(Direction.W, 0) to Point(0, mid),
        )
        return doors.mapValues { (_, from) ->
            val dist = bfs(from) { p -> p.getNeighbours().filter { grid[it] == '.' } }
            doors.mapNotNull { (door, to) -> dist[to]?.let { door to it.toLong() } }.toMap()
        }.pruned()
    }

    /** [room]'s template filled with [blocks], each of which has [doorsPerSide] door positions along each wall. */
    private fun expand(room: Room, blocks: Map<Char, Block>, doorsPerSide: Long): Block {
        val grid = room.recursive.toPointGrid()
        fun blockAt(cell: Point) = blocks.getValue(grid.getValue(cell))

        fun neighbours(node: Node): List<Pair<Node, Long>> {
            val inside = blockAt(node.cell).getValue(node.door)
                .filterKeys { it != node.door }
                .map { (door, steps) -> Node(node.cell, door) to steps }
            val next = node.cell + node.door.side
            val across = Door(node.door.side.opposite, node.door.index)
            val through = if (next.inBounds(size, size) && across in blockAt(next)) listOf(Node(next, across) to 1L) else emptyList()
            return inside + through
        }

        // Sub-block doors on the template's edge become this block's doors
        val outer = grid.keys
            .flatMap { cell -> blockAt(cell).keys.map { Node(cell, it) } }
            .filter { !(it.cell + it.door.side).inBounds(size, size) }
            .associateWith { (cell, door) ->
                val along = if (door.side == Direction.N || door.side == Direction.S) cell.x else cell.y
                Door(door.side, along * doorsPerSide + door.index)
            }

        return outer.entries.associate { (node, door) ->
            val dist = dijkstraAllLong(node, ::neighbours)
            door to outer.mapNotNull { (other, otherDoor) -> dist[other]?.let { otherDoor to it } }.toMap()
        }.pruned()
    }

    /** Drops doors that lead nowhere else inside the block: entering one is always a dead end. */
    private fun Block.pruned(): Block {
        val live = filter { (door, reachable) -> reachable.keys.any { it != door } }.keys
        return live.associateWith { getValue(it).filterKeys { it in live } }
    }

    private fun pow(base: Int, exp: Int): Long = (1..exp).fold(1L) { acc, _ -> acc * base }
}
