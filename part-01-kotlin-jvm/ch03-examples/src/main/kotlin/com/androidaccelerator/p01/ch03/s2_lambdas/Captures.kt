package com.androidaccelerator.p01.ch03.s2_lambdas

fun visitAll(numbers: List<Int>, visit: (Int) -> Unit) {    // not inline
    for (number in numbers) visit(number)
}

fun sum(numbers: List<Int>): Int {
    var total = 0
    visitAll(numbers) { total += it }                       // 👈 captures a var
    return total
}

fun constantLabel(): () -> String = { "Order" }
fun labelFor(id: String): () -> String = { "Order $id" }    // 👈 captures a val
