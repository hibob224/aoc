package utils

/**
 * Cardinal directions on a y-down grid (row 0 is the top line of the input).
 * Declared in clockwise order, so turning is just an ordinal shift.
 */
enum class Direction(val delta: Point) {
    N(Point(0, -1)),
    E(Point(1, 0)),
    S(Point(0, 1)),
    W(Point(-1, 0));

    val right: Direction get() = entries[(ordinal + 1) % 4]
    val left: Direction get() = entries[(ordinal + 3) % 4]
    val opposite: Direction get() = entries[(ordinal + 2) % 4]

    /** Number of 90° turns (0, 1 or 2) needed to face [to], whichever way is shorter. */
    fun turns(to: Direction): Int = minOf((to.ordinal - ordinal).mod(4), (ordinal - to.ordinal).mod(4))

    /** Turn [quarterTurns] × 90° clockwise; negative values turn anticlockwise. */
    fun rotate(quarterTurns: Int): Direction = entries[(ordinal + quarterTurns).mod(4)]

    companion object {
        /** Parses arrows (`^>v<`), `UDLR` and compass letters (`NESW`). */
        fun of(c: Char): Direction = when (c) {
            '^', 'U', 'N' -> N
            '>', 'R', 'E' -> E
            'v', 'D', 'S' -> S
            '<', 'L', 'W' -> W
            else -> error("Unknown direction: $c")
        }
    }
}
