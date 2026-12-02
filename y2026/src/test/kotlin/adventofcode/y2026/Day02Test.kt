package adventofcode.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day02Test {

    @Test
    fun solvePartOne() {
        assertEquals(11, Day02.solvePartOne("roygbv"))
        assertEquals(30, Day02.solvePartOne("vbgyor"))
        assertEquals(35, Day02.solvePartOne("vvvvvv"))
    }

    @Test
    fun solvePartTwo() {
        assertEquals(33, Day02.solvePartTwo("vrvbvg"))
        assertEquals(55, Day02.solvePartTwo("groovyyoyo"))
        assertEquals(103, Day02.solvePartTwo("roygbvroygbvroygbv"))
        assertEquals(6, Day02.solvePartTwo("r"))
    }
}