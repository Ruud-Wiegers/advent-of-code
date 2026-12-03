package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day03.solve()

object Day03 : AdventSolution(2026, 3, "???") {

    override fun solvePartOne(input: String): Int {
        val grid = input.lines()

        val corners = (0 until grid.lastIndex).flatMap { y ->
            (0 until grid[0].lastIndex).map { x -> Vec2(x, y) }
        }

        fun isSquare(corner: Vec2, length:Int): Boolean {
            if (corner.x+length !in grid.indices || corner.y+length !in grid.indices)
                return false
            return grid[corner.y][corner.x] == '#'
                    && grid[corner.y][corner.x+length] == '#'
                    && grid[corner.y + length][corner.x] == '#'
                    && grid[corner.y + length][corner.x+length] == '#'
        }

        return corners.sumOf { c->
            (1..grid.size).count { l -> isSquare(c, l) }

        }
    }

    override fun solvePartTwo(input: String): Int {
        val grid = input.lines()

        fun isSquare(c: Vec2, d:Vec2): Boolean {
            fun Vec2.rotateRight() = Vec2(-this.y, this.x)
            val c2 = c + d
            val c3 = c2 + d.rotateRight()
            val c4 = c3 + d.rotateRight().rotateRight()
            val points = listOf(c, c2, c3, c4)

            fun isTree(p: Vec2) = grid.getOrNull(p.y)?.getOrNull(p.x) == '#'

            return points.all { isTree(it) }
        }

        val corners = (0 until grid.lastIndex).flatMap { y ->
            (0 until grid[0].lastIndex).map { x -> Vec2(x, y) }
        }


        return corners.sumOf { c->
            ((-c.y)..0).sumOf { dy ->
                (1..grid.size).count { dx -> isSquare(c, Vec2(dx,dy)) }
            }
        }
    }
}