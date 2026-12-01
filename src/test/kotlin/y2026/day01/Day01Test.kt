package y2026.day01

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day01Test {

    private val day = Day01()

    @Test
    fun solvePartOne() {
        assertEquals(51261734, day.solvePartOne())
    }

    @Test
    fun solvePartTwo() {
        assertEquals(317759715, day.solvePartTwo())
    }
}
