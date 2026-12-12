package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import adventofcode.util.vector.neighbors

fun main() = Day12.solve()

object Day12 : AdventSolution(2026, 12, "???") {

    override fun solvePartTwo(input: String) = "Free Star!"
    override fun solvePartOne(input: String): Int {
        val rooms = parseInput(input)

        val terminals = rooms.associate { it.name to solveInstanceMaze(it.instance) }



        return 0
    }


    private fun parseInput(input: String): List<RoomInput> = input.split("\n\n\n").map { room ->
        val (label, template, instance) = room.split("\n\n")
        RoomInput(label.substringAfter('\"')[0], template.lines(), instance.lines())
    }

    private fun solveInstanceMaze(maze: List<String>): Distances {
        val path = buildSet {
            maze.forEachIndexed { y, line ->
                line.forEachIndexed { x, c ->
                    if (c == '.') add(Vec2(x, y))
                }
            }
        }
        val n = path.minBy { it.y }
        val e = path.maxBy { it.x }
        val s = path.maxBy { it.y }
        val w = path.minBy { it.x }
        val exits = listOf(n, e, w, s)

        return exits.associateWith { start ->
            exits.filterNot { it == start }
                .associateWith { goal -> distanceBetween(start, goal, path) }
                .filterValues { it != null }
                .mapValues { it.value!! }
        }
    }

    private fun distanceBetween(start: Vec2, goal: Vec2, path: Set<Vec2>): Int? {
        var open = setOf(start)
        val closed = mutableSetOf<Vec2>()

        var steps = 0
        while (open.isNotEmpty()) {
            if (goal in open) return steps
            steps++

            val new = open.flatMap { it.neighbors() }.filter { it in path }.filterNot { it in closed }.toSet()
            closed += open
            open = new
        }

        return null
    }
}


private typealias Distances = Map<Vec2, Map<Vec2, Int>>


private fun combine(groups: List<AdjacencyMatrix>) {
    val locations = groups.flatMap { it.locations }
    val distances = Array<IntArray>(locations.size) { IntArray(locations.size) { AdjacencyMatrix.NO_PATH } }
    //copy each block
    //mark adjacent locations as distance 1
}


private class AdjacencyMatrix(val locations: List<Vec2>, val distances: Array<IntArray>) {

    fun cullToEdges(): AdjacencyMatrix {
        val n = locations.minOf { it.y }
        val e = locations.maxOf { it.x }
        val s = locations.maxOf { it.y }
        val w = locations.minOf { it.x }
        val toKeep =
            locations.indices.filter { locations[it].y == n || locations[it].y == s || locations[it].x == w || locations[it].x == e }

        return cull(toKeep)
    }

    fun cullToReachable(): AdjacencyMatrix {
        val toKeep = locations.indices.filterNot { distances[it].all(NO_PATH::equals) }
        return cull(toKeep)
    }

    private fun cull(toKeep: List<Int>): AdjacencyMatrix {
        return AdjacencyMatrix(
            locations = toKeep.map { locations[it] },
            distances = toKeep.map { s -> toKeep.map { t -> distances[s][t] }.toIntArray() }.toTypedArray()
        )
    }

    companion object {
        const val NO_PATH: Int = Int.MAX_VALUE
    }


}

private data class RoomInput(val name: Char, val template: List<String>, val instance: List<String>)


