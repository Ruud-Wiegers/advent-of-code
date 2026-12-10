package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.collections.takeWhileDistinct
import adventofcode.util.vector.Direction
import adventofcode.util.vector.Direction.*
import adventofcode.util.vector.Vec2
import adventofcode.y2026.Day09.Connected.*
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day09.solve()

object Day09 : AdventSolution(2026, 9, "Peaceful Parlor") {

    override fun solvePartOne(input: String): Long {
        val g = input.lines()

        val new = generateSequence(g, ::step).takeWhileDistinct().last()

        return new.indices.sumOf { y ->
            new[y].indices.sumOf { x ->
                cost(new[y][x]) * (1 + y + 1000L * x)
            }
        }

    }

    override fun solvePartTwo(input: String): Long {
        val g = input.lines()

        val new = generateSequence(g, ::step).takeWhileDistinct().last()

        // one step should be: the forced steps unil exhausted
        // then color each snake a different color, mark the endpoints
        // for each endpoint, if going one way forces a loop, go the other way instead
        // rerun the whole thing (take forced steps,


        return new.indices.sumOf { y ->
            new[y].indices.sumOf { x ->
                cost(new[y][x]) * (1 + y + 1000L * x)
            }
        }
    }

    enum class Connected { YES, NO, UNKNOWN }

    fun connection(grid: List<String>, pos: Vec2, direction: Direction): Connected {
        val char = grid.getOrNull(pos.y)?.getOrNull(pos.x) ?: return NO
        if (char == '.') return UNKNOWN
        if (char == '#') return NO
        val connection = char in when (direction) {
            UP -> "J|L"
            DOWN -> "7|F"
            RIGHT -> "L-F"
            LEFT -> "J-7"
        }
        return if (connection) YES else NO
    }

    fun determine(grid: List<String>, pos: Vec2): Char {
        val current = grid[pos.y][pos.x]
        if (current != '.') return current
        val c = Direction.entries.associateWith { dir -> connection(grid, pos + dir.vector, dir.reverse) }
        return when {
            (c[UP] == YES && c[LEFT] == YES) || (c[RIGHT] == NO && c[DOWN] == NO) -> 'J'
            (c[UP] == YES && c[RIGHT] == YES) || (c[LEFT] == NO && c[DOWN] == NO) -> 'L'
            (c[DOWN] == YES && c[LEFT] == YES) || (c[RIGHT] == NO && c[UP] == NO) -> '7'
            (c[DOWN] == YES && c[RIGHT] == YES) || (c[LEFT] == NO && c[UP] == NO) -> 'F'
            (c[DOWN] == YES && c[UP] == YES) || (c[LEFT] == NO && c[RIGHT] == NO) -> '|'
            (c[LEFT] == YES && c[RIGHT] == YES) || (c[UP] == NO && c[DOWN] == NO) -> '-'
            else -> '.'
        }
    }

    fun step(old: List<String>): List<String> = old.indices.map { y ->
        old[0].indices.map { x ->
            determine(old, Vec2(x, y))
        }.joinToString("")
    }


    fun cost(char: Char): Int = when (char) {
        '|' -> 2
        '-' -> 3
        'F' -> 5
        '7' -> 7
        'L' -> 11
        'J' -> 13
        else -> 0
    }


}