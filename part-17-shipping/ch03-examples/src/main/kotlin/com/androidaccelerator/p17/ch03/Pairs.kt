package com.androidaccelerator.p17.ch03

/** For [n] switches: a small set of tests in which each pair of switches occurs in all four combinations. */
fun pairwise(n: Int): List<List<Boolean>> {
    val open = buildSet {
        for (a in 0 until n) for (b in a + 1 until n)
            for (x in listOf(false, true)) for (y in listOf(false, true)) add(Four(a, x, b, y))
    }.toMutableSet()
    val tests = mutableListOf<List<Boolean>>()
    while (open.isNotEmpty()) {
        val row = arrayOfNulls<Boolean>(n)
        open.first().let { row[it.a] = it.x; row[it.b] = it.y }
        for (i in 0 until n) if (row[i] == null) {
            row[i] = listOf(false, true).maxBy { value ->
                row[i] = value
                open.count { it.fits(row) && (it.a == i || it.b == i) }
            }
        }
        open.removeIf { it.fits(row) }
        tests += row.map { it!! }
    }
    return tests
}

private data class Four(val a: Int, val x: Boolean, val b: Int, val y: Boolean) {
    fun fits(row: Array<Boolean?>) = row[a] == x && row[b] == y
}
