package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.algorithm.transposeString
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day04.solve()

object Day04 : AdventSolution(2026, 4, "Perilous Pier") {

    override fun solvePartOne(input: String) =
        input.lines().sumOf(::calculatePrice)

    override fun solvePartTwo(input: String) =
        input.replace("\n", "").let(::calculatePrice)

    fun calculatePrice(barcode: String) =
        (1..barcode.length).first { length ->
            barcode.chunked(length)
                .transposeString()
                .all { (it.toSet() - '?').size <= 1 }
        }
}