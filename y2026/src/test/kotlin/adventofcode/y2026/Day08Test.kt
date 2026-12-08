package adventofcode.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day08Test {

    @Test
    fun solvePartOne() {
        assertEquals("dceacbed", Day08.solvePartOne(input))
    }

    @Test
    fun solvePartTwo() {
        assertEquals("edebcaac", Day08.solvePartTwo(input))
    }

    private val input = """Seed: abcde
Password start: 60
Password length: 8"""
}