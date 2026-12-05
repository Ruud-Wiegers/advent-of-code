package adventofcode.y2026

import adventofcode.io.AdventSolution

fun main() = Day05.solve()

object Day05 : AdventSolution(2026, 5, "Rhythmic Factory") {

    override fun solvePartOne(input: String): Int {
        val buttons = parseInput(input)
        val seen = mutableSetOf<Int>()

        var open = setOf(0)

        repeat(3) {
            val new = (open).flatMap { c ->
                buttons.map { button ->
                    button.press(c)
                }
            }.toSet()
            seen += open
            open = new - seen
        }

        return (seen + open).sum()
    }


    override fun solvePartTwo(input: String): Int {
        val buttons = parseInput(input)
        val seen = mutableSetOf<Int>()

        var open = setOf(0)

        while (open.isNotEmpty()) {
            val new = (open).flatMap { c ->
                buttons.mapNotNull { button ->
                    button.press(c).takeIf { it < 10000 }

                }
            }.toSet()
            seen += open
            open = new - seen
        }

        return seen.sum()
    }

    //[*6] [1->9] [9] [3] [0->4] [oct] [bksp] [/3] [*5]
    private val inputs = listOf(
        Button.Times(6),
        Button.Replace(1, 9),
        Button.Append(9),
        Button.Append(3),
        Button.Replace(0, 4),
        Button.Oct,
        Button.Backspace,
        Button.Div(3),
        Button.Times(5)
    )

    //[9] [*9] [/2] [1->9] [oct] [bksp]
    private val testInput = listOf(
        Button.Append(9),
        Button.Times(9),
        Button.Div(2),
        Button.Replace(1, 9),
        Button.Oct,
        Button.Backspace
    )

    private fun parseInput(input: String): List<Button> = input.split(" ").map {
        when {
            r.matches(it) -> {
                val (o, d) = r.matchEntire(it)!!.destructured
                when (o) {
                    "" -> Button.Append(d.toInt())
                    "*" -> Button.Times(d.toInt())
                    "/" -> Button.Div(d.toInt())
                    else -> error("")
                }
            }

            r2.matches(it) -> {
                val (a, b) = r2.matchEntire(it)!!.destructured
                Button.Replace(a.toInt(), b.toInt())
            }

            it == "[oct]" -> Button.Oct
            it == "[bksp]" -> Button.Backspace
            else -> error("Invalid input")
        }
    }

    val r = """\[(.?)(\d)]""".toRegex()
    val r2 = """\[(\d)->(\d)]""".toRegex()


    private sealed class Button {
        abstract fun press(input: Int): Int

        data class Append(val digit: Int) : Button() {
            override fun press(input: Int) = "$input$digit".toInt()
        }

        data class Times(val digit: Int) : Button() {
            override fun press(input: Int) = input * digit
        }

        data class Div(val digit: Int) : Button() {
            override fun press(input: Int) = input / digit
        }

        data class Replace(val old: Int, val new: Int) : Button() {
            override fun press(input: Int) = input.toString().replace(old.toString(), new.toString()).toInt()
        }

        object Oct : Button() {
            override fun press(input: Int) = input.toString(8).toInt()
        }

        object Backspace : Button() {
            override fun press(input: Int) = input / 10
        }
    }

}
