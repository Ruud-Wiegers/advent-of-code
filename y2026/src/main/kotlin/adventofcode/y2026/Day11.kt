package adventofcode.y2026

import adventofcode.io.AdventSolution

fun main() = Day11.solve()

object Day11 : AdventSolution(2026, 11, "Sprawling Warehouse") {

    override fun solvePartOne(input: String) = parseInput(input)
        .fold(2026L) { acc, line -> line.eval(acc) }

    override fun solvePartTwo(input: String): Long {

        fun applyLine(interval: LongRange, line: Line): LongRange {
            val p1 = line.eval(interval.first)
            val p2 = line.eval(interval.last)
            return LongRange(minOf(p1, p2), maxOf(p1, p2))
        }

        fun processLine(interval: LongRange, line: Line): List<LongRange> {
            return when (line.g) {
                Guard.Default -> listOf(applyLine(interval, line))
                is Guard.Gt -> {
                    if (line.g.value < interval.first) listOf(applyLine(interval, line))
                    else if (interval.last <= line.g.value) listOf(interval)
                    else {
                        val i1 = LongRange(interval.first, line.g.value)
                        val i2 = LongRange(line.g.value + 1, interval.last)
                        listOf(i1, applyLine(i2, line))
                    }
                }

                is Guard.Lt -> {
                    if (line.g.value <= interval.first) listOf(interval)
                    else if (interval.last < line.g.value) listOf(applyLine(interval, line))
                    else {
                        val i1 = LongRange(interval.first, line.g.value - 1)
                        val i2 = LongRange(line.g.value, interval.last)
                        listOf(applyLine(i1, line), i2)
                    }
                }
            }
        }

        //running the instructions over ~ the entire interval of longs
        //the guard statements cut up these intervals
        //in the course of the program, we'll get many instances of the same interval
        //thus, we'll keep a frequency map of the intervals instead of writing out duplicates
        val initial = mapOf(LongRange(-2_000_000_000_000_000_000, 2_000_000_000_000_000_000) to 1L)
        return parseInput(input).fold(initial) { intervals, line ->
                intervals.flatMap { (i, count) -> processLine(i, line).map { it to count } }
                    .groupBy { it.first }
                    .mapValues { (_, v) -> v.map { it.second }.reduce(Long::plus) }
            }.filterKeys { 2026L in it }.entries.sumOf { it.value }

    }


    private fun parseInput(input: String): List<Line> {
        return input.lines().map { line ->
            val gl = line.substringAfter("if acc < ", "")
            val gg = line.substringAfter("if acc > ", "")
            val guard = when {
                gl.isNotEmpty() -> Guard.Lt(gl.toLong())
                gg.isNotEmpty() -> Guard.Gt(gg.toLong())
                else -> Guard.Default
            }
            val isPlus = line.startsWith("acc = acc + ")
            if (isPlus)
                Line.Plus(line.substringAfter("acc = acc + ").substringBefore(" ").toLong(), guard)
            else
                Line.Minus(line.substringAfter("acc = ").substringBefore(" ").toLong(), guard)
        }
    }
}


private sealed interface Guard {
    fun guard(acc: Long): Boolean

    object Default : Guard {
        override fun guard(acc: Long) = true
    }

    data class Lt(val value: Long) : Guard {
        override fun guard(acc: Long) = acc < value
    }

    data class Gt(val value: Long) : Guard {
        override fun guard(acc: Long) = acc > value
    }
}


private sealed class Line(val g: Guard) {
    fun eval(acc: Long): Long = if (g.guard(acc)) op(acc) else acc
    abstract fun op(acc: Long): Long
    class Plus(val v: Long, g: Guard) : Line(g) {
        override fun op(acc: Long) = acc + v
    }

    class Minus(val v: Long, g: Guard) : Line(g) {
        override fun op(acc: Long) = v - acc
    }
}