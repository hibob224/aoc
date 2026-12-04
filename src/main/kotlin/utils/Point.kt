package utils

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sqrt

data class Point(val x: Int, val y: Int) {

    companion object {
        val ORIGIN = Point(0, 0)

        val neighbourDirections =
            mutableListOf(Point(x = 0, y = 1), Point(x = 0, y = -1), Point(x = 1, y = 0), Point(x = -1, y = 0))
        val diagonalNeighbourDirections =
            mutableListOf(Point(x = 1, y = 1), Point(x = -1, y = -1), Point(x = 1, y = -1), Point(x = -1, y = 1))
    }

    val n: Point
        get() = this + Point(0, -1)
    val e: Point
        get() = this + Point(1, 0)
    val s: Point
        get() = this + Point(0, 1)
    val w: Point
        get() = this + Point(-1, 0)

    fun angle(other: Point) = atan2((other.x - x).toDouble(), (other.y - y).toDouble())

    fun degrees(other: Point): Double {
        var x = Math.toDegrees(angle(other))
        if (x < 0.0) {
            x += 360
        }
        if (x == 0.0) {
            return 0.0
        }
        return 360 - x
    }

    fun manhattan(other: Point): Int = abs(x - other.x) + abs(y - other.y)

    fun euclidean(other: Point): Double = sqrt((other.x - x).toDouble().pow(2) + (other.y - y).toDouble().pow(2))

    fun getNeighbours(diagonal: Boolean = false): List<Point> = if (diagonal) {
        neighbourDirections + diagonalNeighbourDirections
    } else {
        neighbourDirections
    }.map {
        copy(x = x + it.x, y = y + it.y)
    }

    fun getNeighbour(direction: Char): Point = when (direction) {
        '^' -> n
        '>' -> e
        'v' -> s
        '<' -> w
        else -> error("Unknown direction: $direction")
    }

    operator fun plus(other: Point) = Point(other.x + x, other.y + y)

    operator fun minus(other: Point) = Point(x - other.x, y - other.y)

    operator fun times(k: Int) = Point(x * k, y * k)

    operator fun unaryMinus() = Point(-x, -y)

    operator fun plus(direction: Direction) = this + direction.delta

    /** Moves [steps] in [direction]. */
    fun move(direction: Direction, steps: Int = 1) = this + direction.delta * steps

    /** Wraps into a `width × height` grid, handling negative coordinates. */
    fun mod(width: Int, height: Int) = Point(x.mod(width), y.mod(height))

    /** Rotates 90° clockwise around the origin (y-down grid: N → E → S → W). */
    fun rotateCw() = Point(-y, x)

    /** Rotates 90° anticlockwise around the origin (y-down grid: N → W → S → E). */
    fun rotateCcw() = Point(y, -x)

    /** King-move distance: diagonal steps count as 1. */
    fun chebyshev(other: Point): Int = maxOf(abs(x - other.x), abs(y - other.y))

    /**
     * Each component clamped to -1, 0 or 1: a single step towards wherever this vector points.
     * Usually applied to a difference, `(target - current).sign`, to step one square toward a target.
     *
     * ```
     * Point(5, -7).sign // (1, -1)
     *
     * // Walk from start to end, both included. Recompute the step each time: a fixed
     * // `(end - start).sign` only lands on `end` for horizontal, vertical or 45° lines,
     * // and loops forever otherwise.
     * var p = start
     * while (p != end) { visit(p); p += (end - p).sign }
     * visit(end)
     *
     * // Make a follower catch up (rope tail, 2022/09)
     * if (tail.chebyshev(head) > 1) tail += (head - tail).sign
     * ```
     *
     * For other angles the walk moves diagonally until one axis lines up, then straight:
     * (0,0) → (5,2) visits (0,0) (1,1) (2,2) (3,2) (4,2) (5,2). It always reaches the target,
     * but not along the true line.
     */
    val sign: Point
        get() = Point(x.sign, y.sign)

    fun inBounds(width: Int, height: Int) = x in 0..<width && y in 0..<height

    override fun toString(): String = "($x, $y)"
}

//region Shortest path
/**
 * Cheapest path from [start] to [target] across the grid, moving in 4 directions within the given ranges. [score] returns the cost of
 * moving to `newPos`, or -1 if it can't be entered (i.e. a 'wall'). `newTerrain` is null for positions not in the map.
 *
 * Returns the path (from [start] to [target], both included) and its total cost. Throws if [target] can't be reached.
 */
fun <T> Map<Point, T>.shortestPath(
    start: Point,
    target: Point,
    gridWidthRange: IntRange = 0..keys.maxOf { it.x },
    gridHeightRange: IntRange = 0..keys.maxOf { it.y },
    score: (currentPos: Point, newPos: Point, newTerrain: T?) -> Int,
): Pair<List<Point>, Int> {
    val result = dijkstra(start, { it == target }) { current ->
        current.getNeighbours()
            .filter { it.x in gridWidthRange && it.y in gridHeightRange }
            .mapNotNull { next ->
                val cost = score(current, next, get(next))
                if (cost == -1) null else next to cost
            }
    } ?: error("Couldn't find a path")
    return result.path to result.cost
}

/** [shortestPath] on a character grid where every step costs 1 and [wall] can't be entered. */
fun Map<Point, Char>.shortestPath(start: Point, target: Point, wall: Char = '#'): Pair<List<Point>, Int> =
    shortestPath(start, target) { _, _, terrain -> if (terrain == wall) -1 else 1 }
//endregion

fun <T> List<String>.toPointGrid(mapper: (Point, Char) -> T): Map<Point, T> =
    flatMapIndexed { y, line ->
        line.mapIndexed { x, c ->
            val pos = Point(x, y)
            pos to mapper(pos, c)
        }
    }.toMap()

fun List<String>.toPointGrid(): Map<Point, Char> = toPointGrid { _, c -> c }

//region Grid helpers
/** The position of the first cell holding [value], e.g. `grid.find('S')`. Throws if there isn't one. */
fun <T> Map<Point, T>.find(value: T): Point =
    entries.firstOrNull { it.value == value }?.key ?: error("$value not found in grid")

/** Every position holding [value], e.g. `grid.findAll('#')`. */
fun <T> Map<Point, T>.findAll(value: T): Set<Point> = filterValues { it == value }.keys

/** Number of columns, assuming the grid starts at x = 0 (so this is max x + 1, not max x). */
val <T> Map<Point, T>.width: Int get() = keys.maxOf { it.x } + 1

/** Number of rows, assuming the grid starts at y = 0 (so this is max y + 1, not max y). */
val <T> Map<Point, T>.height: Int get() = keys.maxOf { it.y } + 1

/**
 * Splits the grid into 4-connected groups of equal values (garden plots, basins, islands).
 * Every position ends up in exactly one region. Two separate patches of the same letter are separate regions.
 *
 * ```
 * // Fence price: area × perimeter, where perimeter counts edges facing out of the region (2024/12)
 * grid.regions().sumOf { region ->
 *     region.size * region.sumOf { p -> p.getNeighbours().count { it !in region } }
 * }
 *
 * // Only the regions of one kind, e.g. islands of '#'
 * grid.regions().filter { grid.getValue(it.first()) == '#' }
 * ```
 */
fun <T> Map<Point, T>.regions(): List<Set<Point>> {
    val seen = mutableSetOf<Point>()
    return keys.mapNotNull { start ->
        if (start in seen) return@mapNotNull null
        val value = getValue(start)
        floodFill(start) { p -> p.getNeighbours().filter { get(it) == value } }.also(seen::addAll)
    }
}
//endregion

fun <T> Map<Point, T>.traverse(block: (Point, T?) -> Unit) {
    val width = maxOf { it.key.x }
    val height = maxOf { it.key.y }

    repeat(width.inc()) { x ->
        repeat(height.inc()) { y ->
            val point = Point(x, y)
            block(point, get(point))
        }
    }
}

fun Map<Point, Char>.printGrid(default: Char = '.') {
    val width = maxOf { it.key.x }
    val height = maxOf { it.key.y }

    repeat(height.inc()) { y ->
        repeat(width.inc()) { x ->
            print(getOrDefault(Point(x, y), default))
        }
        println()
    }
}

fun pointsInArea(point1: Point, point2: Point): List<Point> {
    val (minY, maxY) = listOf(point1.y, point2.y).sorted()
    val (minX, maxX) = listOf(point1.x, point2.x).sorted()

    return buildList {
        (minY..maxY).forEach { y ->
            (minX..maxX).forEach { x ->
                add(Point(x, y))
            }
        }
    }
}

/**
 * Returns all neighbours within provided [radius], using Manhattan distance
 */
fun Point.neighboursInRadius(radius: Int): List<Point> = buildList {
    for (x in (this@neighboursInRadius.x - radius)..(this@neighboursInRadius.x + radius)) {
        for (y in (this@neighboursInRadius.y - radius)..(this@neighboursInRadius.y + radius)) {
            if (abs(this@neighboursInRadius.x - x) + abs(this@neighboursInRadius.y - y) <= radius) {
                add(Point(x, y))
            }
        }
    }
    remove(this@neighboursInRadius)
}
