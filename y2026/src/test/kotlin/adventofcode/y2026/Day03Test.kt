package adventofcode.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day03Test {

    @Test
    fun solvePartOne() {
        assertEquals(1, Day03.solvePartOne("""
            #...#
            .....
            .....
            .....
            #...#""".trimIndent()))

        assertEquals(30, Day03.solvePartOne("""
            #####
            #####
            #####
            #####
            #####""".trimIndent()))

    }

    @Test
    fun solvePartTwo() {
        assertEquals(6, Day03.solvePartTwo("""
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..""".trimIndent()))

        assertEquals(196, Day03.solvePartTwo("""
            #######
            #######
            #######
            #######
            #######
            #######
            #######""".trimIndent()))
    }
}