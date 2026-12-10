package adventofcode.y2026

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day09Test {

    @Test
    fun solvePartOne() {
        assertEquals(1853455, Day09.solvePartOne(input))
    }

    @Test
    fun solvePartTwo() {
        assertEquals(TODO(), Day09.solvePartTwo(input))
    }

    private val input = """..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
.........."""
}