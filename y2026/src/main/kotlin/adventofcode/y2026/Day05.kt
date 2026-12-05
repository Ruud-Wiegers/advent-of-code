package adventofcode.y2026

import adventofcode.io.AdventSolution
import kotlin.text.toString

fun main() = Day05.solve()

object Day05 : AdventSolution(2026, 5, "Rhythmic Factory") {

    override fun solvePartOne(input: String) =
        findReachableNumbers(parseInput(input), maxButtonPresses = 3)

    override fun solvePartTwo(input: String) =
        findReachableNumbers(parseInput(input))

    private fun parseInput(input: String): List<ButtonPress> = input.split(" ")
        .map { it.removeSurrounding("[", "]") }
        .map { s ->
            when {
                s == "oct" -> { i -> i.toString(8).toInt() }
                s == "bksp" -> { i -> i / 10 }
                "->" in s -> {
                    val (a, b) = s.split("->");
                    { i -> i.toString().replace(a, b).toInt() }
                }

                s.startsWith("*") -> s.drop(1).toInt().let { { i -> i * it } }
                s.startsWith("/") -> s.drop(1).toInt().let { { i -> i / it } }
                else -> s.toInt().let { { i -> i * 10 + it } }
            }
        }

    private fun findReachableNumbers(buttons: List<ButtonPress>, maxButtonPresses: Int? = null): Int {
        val seen = mutableSetOf<Int>()
        var open = setOf(0)
        var step = 0

        while (open.isNotEmpty()) {
            if (maxButtonPresses != null && maxButtonPresses < step++) break
            val new = (open).flatMap { c ->
                buttons.mapNotNull { button ->
                    button(c).takeIf { it < 10000 }
                }
            }.toSet()
            seen += open
            open = new - seen
        }

        return seen.sum()
    }

    private typealias ButtonPress = (Int) -> Int

}
