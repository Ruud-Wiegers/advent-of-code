package adventofcode.y2026

import adventofcode.io.AdventSolution
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day01.solve()

object Day01 : AdventSolution(2026, 1, "Dusty Shed") {

    override fun solvePartOne(input: String): Int = parseInput(input)
        .take(3)
        .reduce(Int::times)

    override fun solvePartTwo(input: String): Int = parseInput(input)
        .takeLast(3)
        .reduce(Int::times)

    private fun parseInput(input: String) = input.lines()
        .map(String::toInt)
        .groupingBy { it }
        .eachCount()
        .entries.sortedByDescending { it.value }
        .map { it.key }

}