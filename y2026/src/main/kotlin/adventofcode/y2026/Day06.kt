package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import adventofcode.util.vector.neighbors
import kotlin.math.absoluteValue
import kotlin.math.sign

fun main() = Day06.solve()

object Day06 : AdventSolution(2026, 6, "???") {

    override fun solvePartOne(input: String): Int {
        val adjacency = parseInput(input)
        val grid = buildGrid(adjacency)
        return grid[grid.size / 2][grid.size / 2]
    }


    override fun solvePartTwo(input: String): String {
        val adjacency = parseInput(input)

        val grid = buildGrid(adjacency)

        fun find(piece: Int): Vec2 {
            for (y in grid.indices) {
                for (x in grid[y].indices) {
                    if (grid[y][x] == piece)
                        return Vec2(x, y)
                }
            }
            error("No match")
        }

        val initialCoordinates = listOf(1, 2, 3, 2026).map { find(it) }


        fun findTranslation(coords: List<Vec2>, targets: List<Vec2>): Vec2? {
            val delta = targets[0] - coords[0]
            val matches = targets.zip(coords).all { it.first == it.second + delta }
            return delta.takeIf { matches }
        }

        val options = buildList {
            add(initialCoordinates)
            add(initialCoordinates.map { Vec2(it.y, it.x) })
            addAll(this.map { it.map { it.copy(x = -it.x) } })
            addAll(this.map { it.map { it.copy(y = -it.y) } })
        }

        val targets = listOf(
            Vec2(47, 30),
            Vec2(29, 59),
            Vec2(56, 35)
        )

        val correctOrientation = options.first {
            findTranslation(it, targets) != null
        }

        val (x, y) = correctOrientation.last() + findTranslation(correctOrientation, targets)!!
        return "$x,$y"


    }


    private fun buildGrid(adjacency: Map<Int, Set<Int>>): List<List<Int>> {
        fun connectionCount(p: Int) = adjacency.getValue(p).size
        fun isConnected(a: Int, b: Int) = b in adjacency.getValue(a)

        val sideLength = adjacency.keys.count { connectionCount(it) == 3 } / 4 + 2
        val grid = List(sideLength) { MutableList(sideLength) { -1 } }

        fun gridNeighbors(pos: Vec2) = pos.neighbors()
            .filter { it.x in grid.indices && it.y in grid.indices }
            .map { grid[it.y][it.x] }

        fun fits(piece: Int, pos: Vec2): Boolean {
            val neighbors = gridNeighbors(pos)
            if (neighbors.size != connectionCount(piece)) return false
            return neighbors.all { it == -1 || isConnected(it, piece) }
        }

        val unusedPieces = adjacency.keys.toMutableSet()

        for (y in grid.indices) {
            for (x in grid[y].indices) {
                val toPlace = unusedPieces.first { fits(it, Vec2(x, y)) }
                grid[y][x] = toPlace
                unusedPieces.remove(toPlace)
            }
        }
        return grid
    }

    private fun parseInput(input: String): Map<Int, Set<Int>> = input.lines().flatMap { line ->
        val (s, ts) = line.split("-")
        val source = s.toInt()
        val targets = ts.split(",").map { it.toInt() }

        targets.flatMap { target -> listOf(source to target, target to source) }
    }
        .groupingBy { it.first }
        .fold(emptySet()) { acc, e -> acc + e.second }
}