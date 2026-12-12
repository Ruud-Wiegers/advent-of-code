package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import adventofcode.util.vector.neighbors

fun main() = Day12.solve()

object Day12 : AdventSolution(2026, 12, "Unfathomable Workshop ") {

    override fun solvePartTwo(input: String) = "Free Star!"
    override fun solvePartOne(input: String): Int {
        val rooms = parseInput(input)

        val mundaneRooms: Map<Char, AdjacencyMatrix> = rooms.associate { it.name to solveInstanceMaze(it.instance).toAdjacenyMatrix() }

        val instanceFactor = rooms.first().instance.size
        var instanceSize = 1

        var current = mundaneRooms
        repeat(9) {
            instanceSize *= instanceFactor
            current=  rooms.associate { it.name to solveTemplateMaze(it.template, current, instanceSize) }
            println(it)
        }

        val solution= current.getValue('T')
        val left = solution.locations.indices.filter { solution.locations[it].x == 0 }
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

/**
 * @param blockSize the width/height of one block in [blocks]' coordinates:
 * the instance size at depth 1, and that times the template size for every level deeper.
 */
private fun solveTemplateMaze(maze: List<String>, blocks: Map<Char, AdjacencyMatrix>, blockSize: Int): AdjacencyMatrix {
    //get an adjacency matrix for each block, offset by its position in the maze
    val blocks = buildList {
        maze.forEachIndexed { y, line ->
            line.forEachIndexed { x, c ->
                val offset = Vec2(x,y) * blockSize
                val t = blocks.getValue(c)
                //shallow copy of distances, should work because of what we're doing
               add( AdjacencyMatrix(t.locations.map { it +offset }, t.distances))
            }
        }
    }
    //combine all matrices
    val combined = combine(blocks)

    //do pathfinding on the big matrix
    combined.distances.solveWithFloydWarshall()

    return combined.cullToEdges().cullToReachable()
}

/**
 * All-pairs shortest paths, in place (Floyd–Warshall): afterwards this[i][j] is the
 * shortest distance from i to j, or NO_PATH. The diagonal is left untouched.
 */
private fun Array<IntArray>.solveWithFloydWarshall() {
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
            this[l1]?.get(l2) ?: AdjacencyMatrix.NO_PATH
        }.toIntArray()
    }.toTypedArray()

    return AdjacencyMatrix(locations, distances)
}

private fun combine(groups: List<AdjacencyMatrix>): AdjacencyMatrix {
    val locations = groups.flatMap { it.locations }
    val distances = Array(locations.size) { IntArray(locations.size) { AdjacencyMatrix.NO_PATH } }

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
            if (l1.distance(l2) == 1) distances[i1][i2] = 1
        }
    }
    return AdjacencyMatrix(locations, distances)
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


