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
            val path = generateSequence(state) { prev[it] }.toList().asReversed()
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
