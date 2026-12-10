package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.algorithm.IState
import adventofcode.util.algorithm.aStar
import adventofcode.util.algorithm.transposeString
import adventofcode.util.collections.splitAfter
import adventofcode.util.vector.Direction
import adventofcode.util.vector.Vec2
import adventofcode.util.vector.neighbors
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day10.solve()

object Day10 : AdventSolution(2026, 10, "Icy Expanse") {

    override fun solvePartOne(input: String) = parseInput(input)
        .map { it.sumOf { maze -> solve(maze) } }
        .reduce(Long::times)

    override fun solvePartTwo(input: String) = parseInput(input)
        .map { solveParallel(it) }
        .reduce(Long::times)

    private fun solve(maze: Maze): Long {

        val seen = mutableSetOf<Vec2>()
        var open = setOf(maze.start)
        var count = 0L
        while (open.isNotEmpty()) {
            if (maze.goal in open) return count
            val next = open.flatMap { it.neighbors() }
                .filter { it !in seen }
                .filter { it in maze.path }
                .toSet()

            seen += open
            open = next
            count++
        }
        error("no solution")
    }

    private fun solveParallel(mazes: List<Maze>): Long {

        val heuristics = mazes.map(::distanceMap)
        fun heuristic(state: List<Vec2>): Int = state
            .mapIndexed { index, vec2 -> heuristics[index].getValue(vec2) }
            .max()

        data class CombinedState(val state: List<Vec2>) : IState {
            override fun getNeighbors(): Sequence<IState> =
                Direction.entries.map { d ->
                    state.mapIndexed { index, vec2 ->
                        val step = vec2 + d.vector
                        if (step in mazes[index].path) step else vec2
                    }
                        .let { CombinedState(it) }
                }.asSequence()

            override val isGoal = state.mapIndexed { index, vec2 ->
                vec2 == mazes[index].goal
            }
                .all { it }


            override val heuristic: Int = heuristic(state)


        }

        val initial = CombinedState(mazes.map { it.start })

        val result = aStar(initial) ?: error("could not find a solution")
        return result.cost.toLong()
    }


    private fun distanceMap(maze: Maze): Map<Vec2, Int> {
        val seen = mutableMapOf<Vec2, Int>()
        var open = setOf(maze.goal)
        var count = 0
        while (open.isNotEmpty()) {
            val next = open.flatMap { it.neighbors() }
                .filter { it !in seen }
                .filter { it in maze.path }
                .toSet()

            seen.putAll(open.associateWith { count })
            open = next
            count++
        }
        return seen
    }


    private fun parseInput(input: String): List<List<Maze>> {
        return input.split("\n\n").map {
            it.lines().transposeString()
                .splitAfter { it.all { it == '#' } }
                .drop(1)
                .map { Maze.fromGrid(it) }
        }
    }

    data class Maze(val start: Vec2, val goal: Vec2, val path: Set<Vec2>) {

        companion object {

            fun fromGrid(grid: List<String>): Maze {
                lateinit var start: Vec2
                lateinit var goal: Vec2
                val path = mutableSetOf<Vec2>()

                grid.forEachIndexed { y, line ->
                    line.forEachIndexed { x, c ->
                        when (c) {
                            '@' -> start = Vec2(x, y)
                            'S' -> goal = Vec2(x, y)
                            '.' -> path += Vec2(x, y)
                        }
                    }
                }
                path += start
                path += goal

                return Maze(start, goal, path)
            }
        }
    }

}