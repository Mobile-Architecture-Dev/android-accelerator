package com.androidaccelerator.p01.ch04.s2_context

class Transaction internal constructor(internal val statements: MutableList<String>)

class OrderDatabase {
    val committed = mutableListOf<String>()

    fun <T> transaction(block: context(Transaction) () -> T): T {
        val transaction = Transaction(mutableListOf())
        val result = block(transaction)
        committed += transaction.statements
        return result
    }
}

context(transaction: Transaction)
fun insertOrder(id: String) {
    transaction.statements += "INSERT order $id"
}

context(transaction: Transaction)
fun reserveStock(id: String) {
    transaction.statements += "UPDATE stock for $id"
}
