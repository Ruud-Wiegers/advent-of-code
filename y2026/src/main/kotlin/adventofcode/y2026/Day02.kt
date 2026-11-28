package adventofcode.y2026

import adventofcode.io.AdventSolution
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day02.solve()

object Day02 : AdventSolution(2026, 2, "???") {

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