package utils

import java.util.PriorityQueue
import kotlin.collections.ArrayDeque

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

/** [dijkstraAll] for costs that can overflow an Int. */
fun <S> dijkstraAllLong(start: S, neighbours: (S) -> Iterable<Pair<S, Long>>): Map<S, Long> {
    val dist = mutableMapOf(start to 0L)
    val queue = PriorityQueue<Pair<S, Long>>(compareBy { it.second })
    queue += start to 0L

    while (queue.isNotEmpty()) {
        val (state, cost) = queue.poll()
        if (cost > dist.getValue(state)) continue
        for ((next, stepCost) in neighbours(state)) {
            val newCost = cost + stepCost
            if (newCost < (dist[next] ?: Long.MAX_VALUE)) {
                dist[next] = newCost
                queue += next to newCost
            }
        }
    }
    return dist
}

fun <S> aStar(
    start: S,
    isEnd: (S) -> Boolean,
    heuristic: (S) -> Int,
    neighbours: (S) -> Iterable<Pair<S, Int>>,
): SearchResult<S>? {
    val dist = mutableMapOf(start to 0)
    val prev = mutableMapOf<S, S>()
    val queue = PriorityQueue<Triple<S, Int, Int>>(compareBy { it.third }) // state, cost, cost + estimate
    queue += Triple(start, 0, heuristic(start))

    while (queue.isNotEmpty()) {
        val (state, cost, _) = queue.poll()
        if (cost > dist.getValue(state)) continue
        if (isEnd(state)) {
            val path = generateSequence(state) { prev[it] }.toList().reversed()
            return SearchResult(state, cost, path)
        }
        for ((next, stepCost) in neighbours(state)) {
            val newCost = cost + stepCost
            if (newCost < (dist[next] ?: Int.MAX_VALUE)) {
                dist[next] = newCost
                prev[next] = state
                queue += Triple(next, newCost, newCost + heuristic(next))
            }
        }
    }
    return null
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

data class Edge<V>(val from: V, val to: V, val weight: Int = 1)

/**
 * A graph of vertices of any comparable type. Every edge has a weight (default 1) so the graph can be used for [bfs] and [dijkstra]. When
 * [directed] is false, [addEdge] links vertices both ways. Adding an edge also adds the vertices.
 *
 * ```
 * // Computers linked in pairs, e.g. "kh-tc" (2024/23)
 * val network = buildGraph<String>(directed = false) {
 *     input.forEach { val (a, b) = it.split("-"); addEdge(a, b) }
 * }
 * network.neighbours("kh")
 *
 * // Plugs straight into the search functions
 * bfs("start", network::neighbours)
 * dijkstra("start", { it == "end" }, network::weightedNeighbours)
 * ```
 */
class Graph<V>(val directed: Boolean = true) {
    private val adjacency = mutableMapOf<V, MutableMap<V, Int>>()

    val vertices: Set<V> get() = adjacency.keys

    /** Every edge. In an undirected graph each edge appears once, in only one direction. */
    val edges: List<Edge<V>>
        get() = buildList {
            val done = mutableSetOf<V>()
            for ((from, out) in adjacency) {
                for ((to, weight) in out) if (directed || to !in done) add(Edge(from, to, weight))
                done += from
            }
        }

    /**
     * Add [v] with no edges, returns false if it already exists
     */
    fun addVertex(v: V): Boolean {
        if (v in adjacency) return false
        adjacency[v] = mutableMapOf()
        return true
    }

    /**
     * Adds an edge, adding [from] and [to] as vertices if they don't already exist. Weight is replaced if edge already exists.
     */
    fun addEdge(from: V, to: V, weight: Int = 1) {
        addVertex(from)
        addVertex(to)
        adjacency.getValue(from)[to] = weight
        if (!directed) adjacency.getValue(to)[from] = weight
    }

    fun addEdge(edge: Edge<V>) = addEdge(edge.from, edge.to, edge.weight)

    /**
     * Remove the edge, both directions if [directed] is false. Returns false if the edge didn't exist
     */
    fun removeEdge(from: V, to: V): Boolean {
        val removed = adjacency[from]?.remove(to) != null
        if (!directed) adjacency[to]?.remove(from)
        return removed
    }

    /**
     * Removes [v] and every edge to or from it, returns false if it didn't exist
     */
    fun removeVertex(v: V): Boolean {
        if (adjacency.remove(v) == null) return false
        adjacency.values.forEach { it.remove(v) }
        return true
    }

    operator fun contains(v: V) = v in adjacency

    fun hasEdge(from: V, to: V) = adjacency[from]?.containsKey(to) == true

    /**
     * Weight of the edge, or null if the edge doesn't exist
     */
    fun weight(from: V, to: V): Int? = adjacency[from]?.get(to)

    /**
     * Vertices reachable from [v], or empty
     */
    fun neighbours(v: V): Set<V> = adjacency[v]?.keys ?: emptySet()

    /**
     * [neighbours], and the weight of their edges. Can be used for [dijkstra]
     */
    fun weightedNeighbours(v: V): List<Pair<V, Int>> = adjacency[v]?.map { (to, w) -> to to w } ?: emptyList()

    /**
     * Vertices with an edge into [v], same as [neighbours] when [directed] is false
     */
    fun predecessors(v: V): Set<V> = if (!directed) neighbours(v) else adjacency.filterValues { v in it }.keys

    override fun toString() = adjacency.entries.joinToString("\n") { (v, out) -> "$v -> ${out.keys}" }
}

/** Creates a [Graph] and fills it in [block]. */
fun <V> buildGraph(directed: Boolean = true, block: Graph<V>.() -> Unit): Graph<V> = Graph<V>(directed).apply(block)

/**
 * Turns an adjacency map, each vertex mapped to the vertices it points to, into a [Graph] with weight 1 on every edge.
 *
 * ```
 * // "7-8", "6-9,8": each vertex followed by the vertices it leads to
 * val graph = input.associate { val (a, b) = it.split("-"); a to b.split(",") }.toGraph()
 * ```
 */
fun <V> Map<V, Iterable<V>>.toGraph(directed: Boolean = true): Graph<V> = buildGraph(directed) {
    for ((from, tos) in this@toGraph) {
        addVertex(from)
        tos.forEach { addEdge(from, it) }
    }
}
