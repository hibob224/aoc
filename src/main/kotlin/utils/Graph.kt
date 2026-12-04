package utils

import java.util.PriorityQueue

data class SearchResult<S>(
    /** The state that satisfied `isEnd`. */
    val end: S,
    /** Total cost from start to [end]. */
    val cost: Int,
    /** Every state from start to [end], both included. */
    val path: List<S>,
)

/**
 * Cheapest path from [start] to the first state matching [isEnd]. [S] can be any state with equality,
 * e.g. `Point`, `Pair<Point, Direction>` or a data class. [neighbours] returns each reachable state with
 * the (non-negative) cost of moving there. Returns null if no end state can be reached.
 */
fun <S> dijkstra(
    start: S,
    isEnd: (S) -> Boolean,
    neighbours: (S) -> Iterable<Pair<S, Int>>,
): SearchResult<S>? {
    val dist = mutableMapOf(start to 0)
    val prev = mutableMapOf<S, S>()
    val queue = PriorityQueue<Pair<S, Int>>(compareBy { it.second })
    queue += start to 0

    while (queue.isNotEmpty()) {
        val (state, cost) = queue.poll()
        if (cost > dist.getValue(state)) continue // stale entry, a cheaper route was already found
        if (isEnd(state)) {
            val path = generateSequence(state) { prev[it] }.toList().reversed()
            return SearchResult(state, cost, path)
        }
        for ((next, stepCost) in neighbours(state)) {
            val newCost = cost + stepCost
            if (newCost < (dist[next] ?: Int.MAX_VALUE)) {
                dist[next] = newCost
                prev[next] = state
                queue += next to newCost
            }
        }
    }
    return null
}

/** Cheapest cost from [start] to every reachable state. */
fun <S> dijkstraAll(start: S, neighbours: (S) -> Iterable<Pair<S, Int>>): Map<S, Int> {
    val dist = mutableMapOf(start to 0)
    val queue = PriorityQueue<Pair<S, Int>>(compareBy { it.second })
    queue += start to 0

    while (queue.isNotEmpty()) {
        val (state, cost) = queue.poll()
        if (cost > dist.getValue(state)) continue
        for ((next, stepCost) in neighbours(state)) {
            val newCost = cost + stepCost
            if (newCost < (dist[next] ?: Int.MAX_VALUE)) {
                dist[next] = newCost
                queue += next to newCost
            }
        }
    }
    return dist
}

/**
 * Steps from [start] to every reachable state, where each move costs 1. Use `bfs(start, next)[end]` for one distance,
 * or the whole map for "how far is everything". States that can't be reached are missing from the map.
 *
 * ```
 * // Fewest steps across a 71×71 grid avoiding walls (2024/18)
 * val dist = bfs(Point(0, 0)) { p -> p.getNeighbours().filter { it.inBounds(71, 71) && it !in walls } }
 * val steps = dist[Point(70, 70)] // null if blocked off
 *
 * // Every open tile within 20 steps of the start
 * val nearby = bfs(grid.find('S')) { p -> p.getNeighbours().filter { grid[it] == '.' } }.filterValues { it <= 20 }
 * ```
 */
fun <S> bfs(start: S, next: (S) -> Iterable<S>): Map<S, Int> {
    val dist = mutableMapOf(start to 0)
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val state = queue.removeFirst()
        val d = dist.getValue(state) + 1
        for (n in next(state)) {
            if (n !in dist) {
                dist[n] = d
                queue.addLast(n)
            }
        }
    }
    return dist
}

/**
 * Every state reachable from [start], [start] included. Cheaper than [bfs] when you only need *which* states
 * are reachable, not how far away they are.
 *
 * ```
 * // Size of the basin around a low point: spread until hitting a 9 (2021/09)
 * val basin = floodFill(lowPoint) { p -> p.getNeighbours().filter { (grid[it] ?: 9) != 9 } }
 * basin.size
 *
 * // Works on any state, not just points: everything connected to "a" in a graph
 * val group = floodFill("a") { edges.getValue(it) }
 * ```
 */
fun <S> floodFill(start: S, next: (S) -> Iterable<S>): Set<S> {
    val seen = mutableSetOf(start)
    val stack = ArrayDeque(listOf(start))
    while (stack.isNotEmpty()) {
        for (n in next(stack.removeLast())) {
            if (seen.add(n)) stack.addLast(n)
        }
    }
    return seen
}
