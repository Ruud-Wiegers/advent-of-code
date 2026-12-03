package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2

fun main() = Day03.solve()

object Day03 : AdventSolution(2026, 3, "Foggy Forest") {

    override fun solvePartOne(input: String): Int {
        val trees: Set<Vec2> = parseInput(input)
        var count = 0
        for (t1 in trees) {
            for (t2 in trees.filter { t2 -> t1.y == t2.y && t1.x < t2.x }) {
                val d = t2 - t1
                val r = Vec2(-d.y, d.x)
                if (t1 + r in trees && t2 + r in trees) count++
            }
        }
        return count
    }

    override fun solvePartTwo(input: String): Int {
        val trees: Set<Vec2> = parseInput(input)
        var count = 0
        for (t1 in trees) {
            for (t2 in trees.filter { t2 -> t1.y <= t2.y && t1.x < t2.x }) {
                val d = t2 - t1
                val r = Vec2(-d.y, d.x)
                val t3 = t1 + r
                val t4 = t2 + r
                if (t3 in trees && t4 in trees) count++
            }
        }
        return count
    }

    private fun parseInput(input: String) = buildSet {
        input.lines().forEachIndexed { y, line ->
            line.forEachIndexed { x, c ->
                if (c == '#') add(Vec2(x, y))
            }
        }
    }
}