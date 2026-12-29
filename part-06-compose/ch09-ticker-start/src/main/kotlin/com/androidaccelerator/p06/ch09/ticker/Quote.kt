package com.androidaccelerator.p06.ch09.ticker

data class Quote(val symbol: String, val cents: Int, val tags: List<String>)

/** What the server sends each second: everything, new objects, and mostly the same content. */
fun fromServer(second: Int) = List(8) { i ->
    Quote("S$i", cents = 1000 + if (i == 0) second else 0, tags = listOf("tech", "eu"))
}

/** For the tests. */
object Runs {
    val rows = mutableListOf<String>()
    var header = 0
    var footer = 0
    var screen = 0
}
