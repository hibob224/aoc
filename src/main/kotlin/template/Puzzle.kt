package template

abstract class Puzzle<P1, P2>(
    val year: Int,
    val day: Int,
    /** True to run every example file (example.txt, example2.txt, ...) instead of the real input. */
    val example: Boolean = false,
) {

    val rawInput = inputOverride ?: InputProvider.provideInput(year, day, example)

    abstract val input: Any

    abstract fun solvePartOne(): P1

    abstract fun solvePartTwo(): P2

    /**
     * Expected answers for the example files, in order: the first entry is for example.txt, the second for
     * example2.txt, and so on. Build each with [expect]. Leave a part out when that example isn't meant for
     * it (AoC often gives part two its own example), and that part won't be run on that file.
     *
     * ```
     * override val examples = listOf(
     *     expect(p1 = 5L),   // example.txt is only for part one
     *     expect(p2 = 2L),   // example2.txt is only for part two
     * )
     * ```
     */
    open val examples: List<Example<P1, P2>> = emptyList()

    /** One entry for [examples]. */
    fun expect(p1: P1? = null, p2: P2? = null): Example<P1, P2> = Example(p1, p2)

    companion object {
        /** Set by the solver while it builds a puzzle for an extra example file, so [rawInput] reads that file. */
        private var inputOverride: String? = null

        internal fun <T> withInput(text: String, block: () -> T): T {
            inputOverride = text
            try {
                return block()
            } finally {
                inputOverride = null
            }
        }
    }
}

/** Expected answers for one example file. A null part isn't checked or run. */
data class Example<out P1, out P2>(val p1: P1?, val p2: P2?)
