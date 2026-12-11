package adventofcode.y2026

import adventofcode.io.AdventSolution
import adventofcode.util.vector.Vec2
import com.microsoft.z3.*


fun main() = Day07.solve()

object Day07 : AdventSolution(2026, 7, "Lava Flows") {

    override fun solvePartOne(input: String): Vec2 {
        var usefulRules = parseInput(input)
        val values = mutableMapOf<String, Vec2>()
        while ("SHOVEL" !in values) {
            usefulRules = usefulRules.filter { it.key !in values }
            val applicable = usefulRules.filter { it.required.all(values::containsKey) }
            applicable.forEach { rule ->
                values[rule.key] = when (rule) {
                    is InferenceRule.Equal -> rule.v
                    is InferenceRule.Between -> (values.getValue(rule.a) + values.getValue(rule.b)) / 2
                    is InferenceRule.Offset -> values.getValue(rule.source) + rule.delta
                }
            }
        }
        return values.getValue("SHOVEL")
    }


    override fun solvePartTwo(input: String): String = z3 {
        val expr = parseInput(input).map { rule ->
            val key = rule.key.toZ3Vec2Const()
            when (rule) {
                is InferenceRule.Equal -> key eq rule.v.toZ3Vec2()
                is InferenceRule.Between -> key eq (rule.a.toZ3Vec2Const() + rule.b.toZ3Vec2Const()) / 2
                is InferenceRule.Offset -> key eq rule.source.toZ3Vec2Const() + rule.delta.toZ3Vec2()
            }
        }
        solve { solver ->
            val v = "X".toZ3Vec2Const()
            expr.forEach { solver.add(it) }
            solver.check()
            val x = solver.model.eval(v.x, true)
            val y = solver.model.eval(v.y, true)

            "$x,$y"
        }
    }
}

private class Z3Vec2(private val ctx: Context, val x: ArithExpr<RealSort>, val y: ArithExpr<RealSort>) {
    operator fun plus(o: Z3Vec2) = Z3Vec2(ctx, ctx.mkAdd(x, o.x), ctx.mkAdd(y, o.y))
    operator fun div(n: Int) = Z3Vec2(ctx, ctx.mkDiv(x, ctx.mkReal(n)), ctx.mkDiv(y, ctx.mkReal(n)))
    infix fun eq(o: Z3Vec2): BoolExpr = ctx.mkAnd(ctx.mkEq(x, o.x), ctx.mkEq(y, o.y))
}

private inline fun <T> z3(block: Z3.() -> T): T = Context().use { Z3(it).block() }

private open class Z3(private val ctx: Context) {
    fun String.toZ3Vec2Const() = Z3Vec2(ctx, ctx.mkRealConst("$this.x"), ctx.mkRealConst("$this.y"))
    fun Vec2.toZ3Vec2() = Z3Vec2(ctx, ctx.mkReal(x), ctx.mkReal(y))

    inline fun <T> Z3.solve(block: (solver: Solver) -> T): T = block(ctx.mkSolver())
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
    class Equal(key: String, val v: Vec2) : InferenceRule(key, emptySet())
    class Between(key: String, val a: String, val b: String) : InferenceRule(key, setOf(a, b))
    class Offset(key: String, val source: String, val delta: Vec2) : InferenceRule(key, setOf(source))
}