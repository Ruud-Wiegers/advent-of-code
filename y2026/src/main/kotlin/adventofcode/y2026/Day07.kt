package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2

fun main() = Day07.solve()

object Day07 : AdventSolution(2026, 7, "Lava Flows") {

    override fun solvePartOne(input: String) = solve(parseInput(input), "SHOVEL")
    override fun solvePartTwo(input: String) = solve(parseInput(input), "X")

    private fun solve(rules: List<InferenceRule>, target: String): Vec2 {

        var usefulRules = rules
        val values = mutableMapOf<String, Vec2>()

        while (target !in values) {
            usefulRules = usefulRules.filter { it.key !in values }
            val applicable = usefulRules.filter { it.required.all { it in values } }
            applicable.forEach { rule ->
                values[rule.key] = rule.solve(values)
            }
            if (applicable.isEmpty()) {
                usefulRules.map { it.key }.distinct().filter { it !in values }.sorted().forEach(::println)
                error("No applicable entries found")
            }
        }
        return values.getValue(target)
    }

    private fun parseInput(input: String): List<InferenceRule> = input.lines().flatMap { line ->
        when {
            "is at" in line -> {
                val (key, c) = line.split(" is at ")
                val (x, y) = c.split(",")
                val pos = Vec2(x.toInt(), y.toInt())

                listOf(InferenceRule.Simple(key, pos))
            }

            "is between" in line -> {
                val (mid, p1, p2) = line.split(" is between ", " and ")

                listOf(
                    InferenceRule.Between(mid, p1, p2),
                    InferenceRule.Extend(p1, p2, mid),
                    InferenceRule.Extend(p2, p1, mid)
                )
            }

            " from " in line -> {
                val (key, c, from) = line.split(" is ", " from ")
                val (x, y) = c.split(",")
                val delta = Vec2(x.toInt(), y.toInt())

                listOf(
                    InferenceRule.Delta(key, from, delta),
                    InferenceRule.Delta(from, key, delta * -1)
                )
            }

            else -> error("Invalid input")
        }
    }
}

private sealed class InferenceRule(
    val key: String,
    val required: Set<String>
) {

    abstract fun solve(values: Map<String, Vec2>): Vec2

    class Simple(key: String, val v: Vec2) : InferenceRule(key, emptySet()) {
        override fun solve(values: Map<String, Vec2>) = v
    }

    class Delta(key: String, val o: String, val delta: Vec2) : InferenceRule(key, setOf(o)) {
        override fun solve(values: Map<String, Vec2>): Vec2 {
            return values.getValue(o) + delta
        }
    }

    class Between(key: String, val a: String, val b: String) : InferenceRule(key, setOf(a, b)) {
        override fun solve(values: Map<String, Vec2>): Vec2 = (values.getValue(a) + values.getValue(b)) / 2
    }

    class Extend(key: String, val a: String, val b: String) : InferenceRule(key, setOf(a, b)) {
        override fun solve(values: Map<String, Vec2>): Vec2 = values.getValue(a) * 2 - values.getValue(b)
    }
}