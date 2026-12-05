package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.algorithm.transposeString

fun main() = Day04.solve()

object Day04 : AdventSolution(2026, 4, "Perilous Pier") {

    override fun solvePartOne(input: String) =
        input.lines().sumOf(::calculateInstructionCount)

    override fun solvePartTwo(input: String) =
        input.replace("\n", "").let(::calculateInstructionCount)

    private fun calculateInstructionCount(barcode: String) =
        (1..barcode.length).first { instructionCount ->
            barcode.chunked(instructionCount)
                .transposeString()
                .all { (it.toSet() - '?').size <= 1 }
        }
}