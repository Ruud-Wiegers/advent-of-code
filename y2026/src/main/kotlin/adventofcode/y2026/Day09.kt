package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.collections.takeWhileDistinct
import adventofcode.util.vector.Direction
import adventofcode.util.vector.Direction.*
import adventofcode.util.vector.Vec2
import adventofcode.util.vector.neighbors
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

        var currentGrid = input.lines().let(Grid::fromGrid)

        while (!currentGrid.isSolved()) {
            currentGrid = generateSequence(currentGrid, Grid::forceValues).takeWhileDistinct().last()

            if (currentGrid.isSolved()) break

            findSectionEnds(currentGrid).filter { it.openA.distance(it.openB) == 1 }.forEach { s ->
                currentGrid.forceNoLoops(s.endA, s.openA, s.openB)
                currentGrid.forceNoLoops(s.endB, s.openB, s.openA)
            }
        }

        return currentGrid.cost()
    }


    private fun Grid.forceNoLoops(endA: Vec2,openA: Vec2,openB: Vec2) {
        val directionToSection = Direction.entries.first { it.vector == endA - openA }
        val directionToLoop = Direction.entries.first { it.vector == openB - openA }
        val candidates = Direction.entries - directionToSection - directionToLoop

        val proper = candidates.singleOrNull { it.reverse !in get(openA + it.vector ).disconnected }

        if (proper != null) {
            val trace = Trace.entries.single { directionToSection in it.connected && proper in it.connected }
            this.set(openA, trace)
        }


    }


    private fun findSectionEnds(grid: Grid): List<SectionEnds> {

        val seen = mutableSetOf<Vec2>()
        fun findEnd(start: Vec2, next: Vec2) = generateSequence(listOf(start, next)) { (a, b) ->
            val c = grid.neighbors(b).find { it != a }
            c?.let { listOf(b, c) }
        }.onEach { seen += it.first() }.last()

        fun trace(start: Vec2): SectionEnds {
            val (a, b) = grid.neighbors(start)

            val (end1, open1) = findEnd(start, a)
            val (end2, open2) = findEnd(start, b)

            return SectionEnds(end1, end2, open1, open2)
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

private data class SectionEnds(
    val endA: Vec2, val endB: Vec2, val openA: Vec2, val openB: Vec2
)

private data class Grid(val traces: List<MutableList<Trace>>) {

    operator fun get(p: Vec2) = traces.getOrNull(p.y)?.getOrNull(p.x) ?: Trace.Obstruction

    fun isSolved() = traces.none { it.any { it == Trace.Unknown } }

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
            }.toMutableList()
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
    fun set(pos: Vec2, trace: Trace) {
        traces[pos.y][pos.x] = trace
    }

    companion object {
        fun fromGrid(grid: List<String>) = Grid(grid.map {
            it.map { s ->
                Trace.entries.first { t -> t.char == s }
            }.toMutableList()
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

    fun isConnected(direction: Direction): Connected = when (direction) {
        in connected -> YES
        in disconnected -> NO
        else -> UNKNOWN
    }
}
