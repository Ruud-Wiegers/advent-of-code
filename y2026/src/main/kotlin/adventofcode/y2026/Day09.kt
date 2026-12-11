package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.collections.takeWhileDistinct
import adventofcode.util.vector.Direction
import adventofcode.util.vector.Direction.*
import adventofcode.util.vector.Vec2
import adventofcode.y2026.Connected.*
import kotlin.collections.indices

fun main() = Day09.solve()

object Day09 : AdventSolution(2026, 9, "Peaceful Parlor") {

    override fun solvePartOne(input: String): Long = generateSequence(
        input.lines().let(Grid::fromGrid),
        Grid::forceValues
    )
        .takeWhileDistinct().last()
        .cost()

    override fun solvePartTwo(input: String): Long {

        val initial = input.lines().let(Grid::fromGrid)
        val forced = generateSequence(initial, Grid::forceValues)
            .takeWhileDistinct().last()

        // one step should be: the forced steps unil exhausted
        // then color each snake a different color, mark the endpoints
        // for each endpoint, if going one way forces a loop, go the other way instead
        // rerun the whole thing (take forced steps,

        return forced.cost()
    }


    private fun findSectionEnds(grid: Grid): List<List<Vec2>> {
        val seen = mutableSetOf<Vec2>()
        fun trace(start: Vec2): List<Vec2> {
            val (a, b) = grid.neighbors(start)

            var left = a
          //  while (open.isNotEmpty()) {
           //     grid[start].

          //  }
            TODO()
        }

        return buildList {
            for (y in grid.traces.indices) {
                for (x in grid.traces[y].indices) {
                    val p = Vec2(x, y)
                    if (p in seen) continue
                    if (grid[p] in listOf(Trace.Obstruction, Trace.Unknown)) continue
                    add(trace(Vec2(x, y)))
                }
            }
        }
    }
}


private data class Grid(val traces: List<List<Trace>>) {

    operator fun get(p: Vec2) = traces.getOrNull(p.y)?.getOrNull(p.x) ?: Trace.Obstruction


    fun neighbors(p: Vec2): List<Vec2> = get(p).connected.map { p + it.vector }

    fun cost() = traces.indices.sumOf { y ->
        traces[y].indices.sumOf { x ->
            traces[y][x].cost * (1 + y + 1000L * x)
        }
    }


    fun forceValues() = Grid(
        traces.indices.map { y ->
            traces[0].indices.map { x ->
                determineForced(Vec2(x, y))
            }
        }
    )

    fun determineForced(pos: Vec2): Trace {
        val current = get(pos)
        if (current != Trace.Unknown) return current
        val c = Direction.entries.associateWith { dir ->
            get(pos + dir.vector).isConnected(dir.reverse)
        }
        return Trace.entries.find { t ->
            t.connected.all { c[it] == YES } || t.disconnected.all { c[it] == NO }
        } ?: Trace.Unknown
    }


    override fun toString() = traces.joinToString("\n") { it.map { it.char }.joinToString("") }

    companion object {
        fun fromGrid(grid: List<String>) = Grid(grid.map {
            it.map { s ->
                Trace.entries.first { t -> t.char == s }
            }
        })
    }

}

private enum class Connected { YES, NO, UNKNOWN }


private enum class Trace(
    val char: Char,
    val connected: List<Direction>,
    val disconnected: List<Direction>,
    val cost: Int
) {
    Vertical('|', listOf(UP, DOWN), listOf(LEFT, RIGHT), 2),
    Horizontal('-', listOf(LEFT, RIGHT), listOf(UP, DOWN), 3),
    F('F', listOf(DOWN, RIGHT), listOf(LEFT, UP), 5),
    Seven('7', listOf(LEFT, DOWN), listOf(UP, RIGHT), 7),
    L('L', listOf(UP, RIGHT), listOf(LEFT, DOWN), 11),
    J('J', listOf(LEFT, UP), listOf(DOWN, RIGHT), 13),
    Unknown('.', emptyList(), emptyList(), 0),
    Obstruction('#', emptyList(), Direction.entries, 0);

    fun isConnected(direction: Direction): Connected = when {
        direction in connected -> YES
        direction in disconnected -> NO
        else -> UNKNOWN
    }
}
