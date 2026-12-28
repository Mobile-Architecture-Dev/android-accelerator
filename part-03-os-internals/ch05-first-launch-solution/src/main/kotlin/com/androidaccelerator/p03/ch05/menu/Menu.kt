package com.androidaccelerator.p03.ch05.menu

data class Dish(val name: String, val cents: Int, val tags: List<String>)

/** Reads lines like `Plum cake;4,50;sweet|fruit`. Written by hand, with many small functions. */
class MenuParser(private val text: String) {
    private var at = 0

    fun parse(): List<Dish> {
        val dishes = ArrayList<Dish>()
        while (at < text.length) dishes += dish()
        return dishes
    }

    private fun dish() = Dish(name = until(';'), cents = cents(until(';')), tags = tags(until('\n')))

    private fun until(end: Char): String {
        val start = at
        while (at < text.length && text[at] != end) at++
        return text.substring(start, at).also { at++ }
    }

    private fun cents(price: String): Int {
        var sum = 0
        for (c in price) if (isDigit(c)) sum = sum * 10 + (c - '0')
        return sum
    }

    private fun isDigit(c: Char) = c in '0'..'9'

    private fun tags(all: String): List<String> = all.split('|')
}

/** What the first screen shows. */
class MenuBoard(private val dishes: List<Dish>) {
    fun lines(): List<String> = dishes
        .filter { "sweet" in it.tags }
        .sortedWith(compareBy({ it.cents }, { it.name }))
        .take(20)
        .map { "${it.name}  ${it.cents / 100},${(it.cents % 100).toString().padStart(2, '0')}" }
}

/** Runs once a day, at night. */
class EndOfDayReport(private val dishes: List<Dish>) {
    fun average(): Int = dishes.sumOf { it.cents } / dishes.size
}
