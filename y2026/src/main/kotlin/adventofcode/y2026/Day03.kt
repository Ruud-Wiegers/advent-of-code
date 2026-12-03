package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2

fun main() = Day03.solve()

object Day03 : AdventSolution(2026, 3, "Foggy Forest") {

    override fun solvePartOne(input: String): Int {
        val grid = input.lines()

        var count = 0
        for (y in grid.indices) {
            for (x in grid[0].indices) {
                for (l in 1 until grid[0].length) {
                    val x1 = x + l
                    val y1 = y + l
                    if (x1 !in grid[0].indices) break
                    if (y1 !in grid.indices) break
                    if (
                        grid[y][x] == '#' &&
                        grid[y][x1] == '#' &&
                        grid[y1][x1] == '#' &&
                        grid[y1][x] == '#'
                    )
                        count++
                }
            }
        }
        return count
    }

    override fun solvePartTwo(input: String): Int {
        val grid = input.lines()

        var count = 0
        for (y in grid.indices) {
            for (x in grid[0].indices) {
                for (l in 1 until grid[0].length) {
                    val x1 = x + l
                    val y1 = y + l
                    if (x1 !in grid[0].indices) break
                    if (y1 !in grid.indices) break
                    for (d in 0 until l)
                    if (
                        grid[y][x+d] == '#' &&
                        grid[y+d][x1] == '#' &&
                        grid[y1][x1-d] == '#' &&
                        grid[y1-d][x] == '#'
                    )
                        count++
                }
            }
        }
        return count
    }
}