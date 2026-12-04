package adventofcode.util.algorithm

fun List<String>.transposeString(): List<String> =
    first().indices.map { index ->
        buildString {
            for (row in this@transposeString) {
                row.getOrNull(index)?.let { append(it) }
            }
        }
    }

fun <T> List<List<T>>.transpose(): List<List<T>> =
    this[0].indices.map { col -> map { it[col] } }