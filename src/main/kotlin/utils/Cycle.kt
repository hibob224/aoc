package utils

/**
 * A simulation that settles into a loop: after [start] steps the state repeats every [length] steps.
 * Built by [findCycle]. Holds every state from step 0 up to and including the first repeat
 * (step `start + length`).
 */
class Cycle<T>(val start: Int, val length: Int, private val states: List<T>) {

    /**
     * The state after [n] steps, without simulating them.
     *
     * ```
     * // Lumber collection after a billion minutes (2018/18)
     * val cycle = findCycle(initialArea, step = ::performMinute)
     * val area = cycle.stateAt(1_000_000_000)
     * ```
     */
    fun stateAt(n: Long): T =
        if (n < states.size) states[n.toInt()]
        else states[start + ((n - start) % length).toInt()]

    /**
     * For a value that keeps growing while the rest of the state loops, e.g. tower height or score. Works when
     * the value grows by the same amount on every lap, which is the usual reason the puzzle is solvable.
     * Use it with a `key` in [findCycle] that leaves the growing value out, otherwise no state ever repeats.
     *
     * ```
     * // Tower height after a trillion rocks (2022/17): the shape of the top rows, the rock and the
     * // jet position repeat, but the height keeps climbing
     * val cycle = findCycle(initial, key = { Triple(it.topRows(), it.rockIndex, it.jetIndex) }, step = ::dropRock)
     * val height = cycle.valueAt(1_000_000_000_000) { it.height.toLong() }
     * ```
     */
    fun valueAt(n: Long, value: (T) -> Long): Long {
        if (n < states.size) return value(states[n.toInt()])
        val laps = (n - start) / length
        val offset = ((n - start) % length).toInt()
        val growthPerLap = value(states[start + length]) - value(states[start])
        return value(states[start + offset]) + laps * growthPerLap
    }

    override fun toString() = "Cycle(start=$start, length=$length)"
}

/**
 * Runs [step] from [initial] until a state repeats and returns the [Cycle] it found. Two states count as the
 * same when their [key]s are equal: by default the whole state, but pass a smaller key when the state carries
 * something that never repeats (a step counter, a growing height) or is expensive to compare.
 *
 * Every state is kept, so [step] must return a new state rather than mutating and returning the same one.
 * Runs forever if the states never repeat.
 *
 * ```
 * val cycle = findCycle(grid) { tilt(it) }
 * cycle.stateAt(1_000_000_000)
 * ```
 */
fun <T> findCycle(initial: T, key: (T) -> Any? = { it }, step: (T) -> T): Cycle<T> {
    val states = mutableListOf(initial)
    val seenAt = mutableMapOf(key(initial) to 0)
    while (true) {
        val next = step(states.last())
        val k = key(next)
        val firstSeen = seenAt[k]
        states += next
        if (firstSeen != null) return Cycle(firstSeen, states.lastIndex - firstSeen, states)
        seenAt[k] = states.lastIndex
    }
}
