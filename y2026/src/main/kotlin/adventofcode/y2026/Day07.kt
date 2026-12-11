package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import com.microsoft.z3.*
import com.microsoft.z3.BoolSort
import com.microsoft.z3.Expr


fun main() = Day07.solve()

object Day07 : AdventSolution(2026, 7, "Lava Flows") {

    override fun solvePartOne(input: String): Vec2 {
        var usefulRules = parseInput(input)
        val values = mutableMapOf<String, Vec2>()
        while ("SHOVEL" !in values) {
            usefulRules = usefulRules.filter { it.key !in values }
            val applicable = usefulRules.filter { it.required.all { it in values } }
            applicable.forEach { rule ->
                values[rule.key] = rule.solve(values)
            }
        }
        return values.getValue("SHOVEL")
    }


    override fun solvePartTwo(input: String): String {
        Context().use { context ->
            val solver = context.mkSolver()

            //functions for building z3 expressions
            fun Int.toZ3Value() = context.mkReal(this)
            fun String.toZ3ValueConst() = context.mkRealConst(this)
            infix fun Expr<*>.equals(other: Expr<*>): BoolExpr = context.mkEq(this, other)
            infix operator fun <R : ArithSort> Expr<R>.plus(other: Expr<R>): Expr<R> = context.mkAdd(this, other)
            infix operator fun <R : ArithSort> Expr<R>.div(other: Expr<R>): Expr<R> = context.mkDiv(this, other)


            //functions for building expressions for x and y simultaneously
            fun String.toZ3Vec2Const() = Pair("${this}.x".toZ3ValueConst(), "${this}.y".toZ3ValueConst())
            fun Vec2.toZ3Vec2() = Pair(x.toZ3Value(), y.toZ3Value())
            fun <T : Expr<*>> addVec2Constraint(
                vararg valuePairs: Pair<T, T>,
                constraint: (List<T>) -> Expr<BoolSort>
            ) {
                solver.add(
                    constraint(valuePairs.map { it.first }),
                    constraint(valuePairs.map { it.second })
                )
            }

            parseInput(input).forEach { rule ->
                when (rule) {
                    is InferenceRule.Equal -> addVec2Constraint(
                        rule.key.toZ3Vec2Const(),
                        rule.v.toZ3Vec2()
                    ) { (key, value) -> key equals value }

                    is InferenceRule.Between -> addVec2Constraint(
                        rule.key.toZ3Vec2Const(),
                        rule.a.toZ3Vec2Const(),
                        rule.b.toZ3Vec2Const()
                    ) { (key, a, b) ->
                        key equals (a + b) / 2.toZ3Value()
                    }

                    is InferenceRule.Offset -> addVec2Constraint(
                        rule.key.toZ3Vec2Const(),
                        rule.source.toZ3Vec2Const(),
                        rule.delta.toZ3Vec2()
                    ) { (key, source, delta) -> key equals source + delta }
                }
            }

            solver.check()
            val (targetX, targetY) = "X".toZ3Vec2Const()
            val x = solver.model.eval(targetX, true)
            val y = solver.model.eval(targetY, true)
            return "$x,$y"
        }
    }
}


private fun parseInput(input: String): List<InferenceRule> = input.lines().map { line ->
    when {
        "is at" in line -> {
            val (key, c) = line.split(" is at ")
            val (x, y) = c.split(",")
            val pos = Vec2(x.toInt(), y.toInt())

            InferenceRule.Equal(key, pos)
        }

        "is between" in line -> {
            val (mid, p1, p2) = line.split(" is between ", " and ")
            InferenceRule.Between(mid, p1, p2)
        }

        " from " in line -> {
            val (key, c, from) = line.split(" is ", " from ")
            val (x, y) = c.split(",")
            val delta = Vec2(x.toInt(), y.toInt())
            InferenceRule.Offset(key, from, delta)
        }

        else -> error("Invalid input")
    }
}


private sealed class InferenceRule(
    val key: String,
    val required: Set<String>
) {

    abstract fun solve(values: Map<String, Vec2>): Vec2

    class Equal(key: String, val v: Vec2) : InferenceRule(key, emptySet()) {
        override fun solve(values: Map<String, Vec2>) = v
    }

    class Offset(key: String, val source: String, val delta: Vec2) : InferenceRule(key, setOf(source)) {
        override fun solve(values: Map<String, Vec2>): Vec2 {
            return values.getValue(source) + delta
        }
    }

    class Between(key: String, val a: String, val b: String) : InferenceRule(key, setOf(a, b)) {
        override fun solve(values: Map<String, Vec2>): Vec2 = (values.getValue(a) + values.getValue(b)) / 2
    }
}