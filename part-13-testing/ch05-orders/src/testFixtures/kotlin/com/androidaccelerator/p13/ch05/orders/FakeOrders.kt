package com.androidaccelerator.p13.ch05.orders

/** Written by the team that owns [Orders]. Everybody else only uses it. */
class FakeOrders(vararg books: String) : Orders {
    private val books = books.toMutableList()
    override fun add(book: String) { books += book }
    override fun all(): List<String> = books.toList()
}
