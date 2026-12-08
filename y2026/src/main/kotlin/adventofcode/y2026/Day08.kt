package adventofcode.y2026

import adventofcode.io.AdventSolution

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

        val blockStarts = buildList {
            add(0L)
            add(seed.length.toLong())
            var step = 1L
            while (last() <= offset + length)
                add(last() + step++)
        }

        fun sourceOf(pos: Long): Long {
            val containingBlock = blockStarts.binarySearch(pos).let { if (it >= 0) it else -2 - it }
            val startOfContainingBlock = blockStarts[containingBlock]
            val offsetInContainingBlock = pos - startOfContainingBlock
            val endOfSourceInterval = containingBlock + containingBlock - 1L
            return endOfSourceInterval - offsetInContainingBlock - 1L
        }

        fun find(l: Long): Char = generateSequence(l, ::sourceOf)
            .first { it in seed.indices }
            .let { seed[it.toInt()] }

        return (0L until length).map { find(offset + it - 1) }.joinToString("")
    }

    private fun parseInput(input: String): Problem {
        val l = input.lines().map { line -> line.substringAfter(": ") }
        return Problem(l[0], l[1].toInt(), l[2].toInt())
    }

    private data class Problem(val seed: String, val offset: Int, val length: Int)
}

