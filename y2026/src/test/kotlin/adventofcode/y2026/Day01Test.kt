package adventofcode.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day01Test {

    @Test
    fun solvePartOne() {
        assertEquals(186276, Day01.solvePartOne(input))
    }

    @Test
    fun solvePartTwo() {
        assertEquals(193050, Day01.solvePartTwo(input))
    }

    private val input = """57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76"""
}