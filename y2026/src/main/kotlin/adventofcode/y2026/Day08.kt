package adventofcode.y2026

import adventofcode.io.AdventSolution
import java.util.Arrays
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day08.solve()

object Day08 : AdventSolution(2026, 8, "Word Pass") {

    override fun solvePartOne(input: String): String {
        val p = parseInput(input)

        val expanded = generateSequence(0, Int::inc).scan(p.seed) { str, l ->
            str + str.subSequence(l, l + l + 1).reversed()
        }
            .first { it.length > p.offset + p.length }

        return expanded.substring(p.offset - 1, p.offset + p.length - 1)
    }

    override fun solvePartTwo(input: String): String {
        val (seed, o, length) = parseInput(input)
        val offset = o + 100_000_000_000_000L

        val blocks = generateSequence(0L, Long::inc)
            .scan(seed.length.toLong(), Long::plus)
            .takeWhile { it <= offset }
            .toList()
            .toTypedArray()
        blocks[0] = 0L


        fun sourceOf(l: Long): Long {
            val containingBlock = blocks.indexOfLast { it <= l }
            val startOfContainingBlock = blocks[containingBlock]
            val offsetInContainingBlock = l - startOfContainingBlock
            val source = containingBlock + containingBlock - offsetInContainingBlock - 2
            return source
        }

        fun find(l: Long): Char {
            return generateSequence(l, ::sourceOf).first { it in seed.indices }.let { seed[it.toInt()] }
        }

        return (0L until length).map { find(offset + it - 1) }.joinToString("")
    }

    private fun parseInput(input: String): Problem {
        val l = input.lines().map { line -> line.substringAfter(": ") }
        return Problem(l[0], l[1].toInt(), l[2].toInt())
    }

    private data class Problem(val seed: String, val offset: Int, val length: Int)
}

