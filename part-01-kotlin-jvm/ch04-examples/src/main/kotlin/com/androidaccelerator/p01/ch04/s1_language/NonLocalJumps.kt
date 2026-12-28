package com.androidaccelerator.p01.ch04.s1_language

data class Row(val id: String?, val amount: String)

fun totalOf(rows: List<Row>): Int {
    var total = 0
    for (row in rows) {
        val id = row.id ?: run {
            println("Row without an id, skipping")
            continue
        }
        if (id == "END") break
        total += row.amount.toIntOrNull() ?: continue
    }
    return total
}
