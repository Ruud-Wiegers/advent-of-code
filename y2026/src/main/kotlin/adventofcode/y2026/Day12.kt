package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import adventofcode.util.vector.neighbors
import kotlin.collections.toLongArray
import kotlin.math.absoluteValue

fun main() = Day12.solve()

object Day12 : AdventSolution(2026, 12, "Unfathomable Workshop ") {

    override fun solvePartTwo(input: String) = "Free Star!"
    override fun solvePartOne(input: String): Long {
        val rooms = parseInput(input)

        val mundaneRooms: Map<Char, AdjacencyMatrix> =
            rooms.associate { it.name to solveInstanceMaze(it.instance).toAdjacenyMatrix() }

        val instanceFactor = rooms.first().instance.size
        var instanceSize = 1L

        var current = mundaneRooms
        repeat(9) {
            instanceSize *= instanceFactor
            current = rooms.associate { it.name to solveTemplateMaze(it.template, current, instanceSize) }
            println(it)
        }

        val solution = current.getValue('T')
        val left = solution.locations.indices.filter { solution.locations[it].x == 0L }
        val max = solution.locations.maxOf { it.x }
        val right = solution.locations.indices.filter { solution.locations[it].x == max }

        return left.minOf { start ->
            right.minOf { end ->
                solution.distances[start][end]
            }
        }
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

private fun solveTemplateMaze(
    maze: List<String>,
    blocks: Map<Char, AdjacencyMatrix>,
    blockSize: Long
): AdjacencyMatrix {
    //get an adjacency matrix for each block, offset by its position in the maze
    val blocks = buildList {
        maze.forEachIndexed { y, line ->
            line.forEachIndexed { x, c ->
                val offset = Vec2Long(x.toLong(), y.toLong()) * blockSize
                val t = blocks.getValue(c)
                //shallow copy of distances, should work because of what we're doing
                add(AdjacencyMatrix(t.locations.map { it + offset }, t.distances))
            }
        }
    }
    //combine all matrices
    val combined = combine(blocks)

    //do pathfinding on the big matrix
    combined.distances.solveWithFloydWarshall()

    return combined.cullToEdges().cullToReachable()
}

private fun Array<LongArray>.solveWithFloydWarshall() {
    val noPath = AdjacencyMatrix.NO_PATH

    for (k in indices) {
        val rowK = this[k]
        for (i in indices) {
            val ik = this[i][k]
            if (i == k || ik == noPath) continue
            val rowI = this[i]
            for (j in indices) {
                if (j == i || j == k) continue
                val kj = rowK[j]
                if (kj == noPath) continue
                val alt = ik + kj
                if (alt < rowI[j]) rowI[j] = alt
            }
        }
    }
}

private typealias Distances = Map<Vec2, Map<Vec2, Int>>

private fun Distances.toAdjacenyMatrix(): AdjacencyMatrix {
    val locations = keys.toList()
    val distances = locations.map { l1 ->
        locations.map { l2 ->
            this[l1]?.get(l2)?.toLong() ?: AdjacencyMatrix.NO_PATH
        }.toLongArray()
    }.toTypedArray()

    return AdjacencyMatrix(locations.map { Vec2Long(it.x.toLong(),it.y.toLong()) }, distances)
}

private fun combine(groups: List<AdjacencyMatrix>): AdjacencyMatrix {
    val locations = groups.flatMap { it.locations }
    val distances = Array(locations.size) { LongArray(locations.size) { AdjacencyMatrix.NO_PATH } }

    //copy each block
    val offsets = groups.scan(0) { acc, it -> acc + it.locations.size }
    groups.forEachIndexed { gi, group ->
        group.distances.forEachIndexed { y, row ->
            row.forEachIndexed { x, dist ->
                distances[y + offsets[gi]][x + offsets[gi]] = dist
            }
        }
    }

    //connect corridors between blocks: mark adjacent locations as distance 1
    locations.forEachIndexed { i1, l1 ->
        locations.forEachIndexed { i2, l2 ->
            if (l1.distance(l2) == 1L) distances[i1][i2] = 1
        }
    }
    return AdjacencyMatrix(locations, distances)
}


private class AdjacencyMatrix(val locations: List<Vec2Long>, val distances: Array<LongArray>) {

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
            distances = toKeep.map { s -> toKeep.map { t -> distances[s][t] }.toLongArray() }.toTypedArray()
        )
    }

    companion object {
        const val NO_PATH: Long = Long.MAX_VALUE
    }


}

private data class RoomInput(val name: Char, val template: List<String>, val instance: List<String>)


private data class Vec2Long(val x: Long, val y: Long){
    operator fun plus(o: Vec2Long) = Vec2Long(x + o.x, y + o.y)
    operator fun minus(o: Vec2Long) = Vec2Long(x - o.x, y - o.y)
    operator fun div(o: Long) = Vec2Long(x / o, y / o)
    operator fun times(o: Long) = Vec2Long(x * o, y * o)
    fun distance(o: Vec2Long) = (o - this).let { it.x.absoluteValue + it.y.absoluteValue }

}