package adventofcode.y2026

import adventofcode.io.AdventSolution

fun main() = Day02.solve()

object Day02 : AdventSolution(2026, 2, "Fulminating Farmland") {

    override fun solvePartOne(input: String): Int = input
        .map("roygbv"::indexOf)
        .fold(0) { position, newWaypoint ->
            val currentWaypoint = position % 6
            val adjustToWaypoint = position - currentWaypoint + newWaypoint
            adjustToWaypoint + if (newWaypoint > currentWaypoint) 0 else 6
        }

    //order all waypoints in order: "rvbgyo"
    //every step, except for the first step off a red waypoint, goes to a new cycle of the rainbow
    //all that remains is the color we're left standing on at the end
    override fun solvePartTwo(input: String): Int {
        val lastcolor = "oygbvr".indexOfFirst { it in input } + 1
        return (input.length - 1) * 6 + lastcolor
    }

}