package adventofcode.y2026

import adventofcode.util.vector.Vec2
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day07Test {

    @Test
    fun solvePartOne() {
        assertEquals(Vec2(10185, 13797), Day07.solvePartOne(input))
    }

    @Test
    fun solvePartTwo() {
        assertEquals("10501,13717", Day07.solvePartTwo(input))
    }

    private val input = """A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from X
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
X is between E and B"""
}