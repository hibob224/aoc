package y2026.day07

import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import template.Example
import template.Puzzle
import template.solve
import utils.Point
import utils.ints

fun main() = solve { Day07() }

class Day07 : Puzzle<Point, Point>(2026, 7, example = false) {

    override val examples: List<Example<Point, Point>> = listOf(expect(p1 = Point(10185, 13797)))

    override val input = rawInput.lines()
    private val points = mutableMapOf<String, Point>()
    private val rules = mutableListOf<Rule>()

    init {
        input.forEach { line ->
            val words = line.split(" ")
            val id = words.first()
            when {
                "is at" in line -> points[id] = line.ints().let { (x, y) -> Point(x, y) }
                "is between" in line -> rules += Rule.Between(id, words[words.size - 3], words.last())
                "from" in line -> rules += Rule.From(id, words.last(), line.ints().let { (x, y) -> Point(x, y) })
            }
        }
    }

    override fun solvePartOne(): Point {
        val points = this.points.toMutableMap()

        fun getCoord(id: String): Point {
            if (id in points) return points.getValue(id)

            // Might be a fluke this works, there can be multiple rules matching each point
            points[id] = when (val puzzle = rules.first { it.id == id }) {
                is Rule.From -> getCoord(puzzle.from) + puzzle.shift
                is Rule.Between -> getCoord(puzzle.a).midpoint(getCoord(puzzle.b))
            }

            return points.getValue(id)
        }

        return getCoord("SHOVEL")
    }

    override fun solvePartTwo(): Point {
        return Context().use { ctx ->
            val solver = ctx.mkSolver()
            // Reals, not ints: midpoints can be half-integers, which Z3 keeps as exact rationals
            val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
            val two = ctx.mkReal(2)

            fun getPoint(id: String) = vars.getOrPut(id) {
                ctx.mkRealConst("${id}_x") to ctx.mkRealConst("${id}_y")
            }

            // Pin known points to their fixed coordinates
            points.forEach { (id, point) ->
                val (x, y) = getPoint(id)
                solver.add(ctx.mkEq(x, ctx.mkReal(point.x)))
                solver.add(ctx.mkEq(y, ctx.mkReal(point.y)))
            }

            // Equations have no direction, so Z3 can solve each rule for whichever side is unknown
            rules.forEach { rule ->
                when (rule) {
                    is Rule.From -> {
                        val (ax, ay) = getPoint(rule.id)
                        val (bx, by) = getPoint(rule.from)
                        solver.add(ctx.mkEq(ax, ctx.mkAdd(bx, ctx.mkReal(rule.shift.x))))
                        solver.add(ctx.mkEq(ay, ctx.mkAdd(by, ctx.mkReal(rule.shift.y))))
                    }
                    is Rule.Between -> {
                        val (px, py) = getPoint(rule.id)
                        val (ax, ay) = getPoint(rule.a)
                        val (bx, by) = getPoint(rule.b)
                        // 2p = a + b avoids division and keeps the system linear
                        solver.add(ctx.mkEq(ctx.mkMul(px, two), ctx.mkAdd(ax, bx)))
                        solver.add(ctx.mkEq(ctx.mkMul(py, two), ctx.mkAdd(ay, by)))
                    }
                }
            }

            // SAT only means a solution exists; it doesn't guarantee X is uniquely determined
            require(solver.check() == Status.SATISFIABLE)

            val model = solver.model
            val (x, y) = getPoint("X")
            // eval(..., true) forces a concrete value; the result is an exact rational, truncated to Int
            val px = (model.eval(x, true) as RatNum).let { it.numerator.int64 / it.denominator.int64 }.toInt()
            val py = (model.eval(y, true) as RatNum).let { it.numerator.int64 / it.denominator.int64 }.toInt()
            Point(px, py)
        }
    }

    sealed class Rule(open val id: String) {
        data class From(override val id: String, val from: String, val shift: Point) : Rule(id)
        data class Between(override val id: String, val a: String, val b: String) : Rule(id)
    }
}
