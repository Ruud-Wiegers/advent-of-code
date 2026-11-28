package adventofcode.y2026

import adventofcode.io.AdventSolution
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day03.solve()

object Day03 : AdventSolution(2026, 3, "???") {

    override fun solvePartOne(input: String) = parseInput(input)
        .solve()

    override fun solvePartTwo(input: String) = parseInput(input)
        .solve()

    private fun parseInput(input: String): String {
        return input
    }

    private fun String.solve(): Int {
        return 0
    }
}