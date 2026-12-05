package adventofcode.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day05Test {

    @Test
    fun solvePartOne() {
        assertEquals(4268, Day05.solvePartOne(input))
    }

    @Test
    fun solvePartTwo() {
        assertEquals(35332647, Day05.solvePartTwo(input))
    }

    private val input = """[9] [*9] [/2] [1->9] [oct] [bksp]"""
}