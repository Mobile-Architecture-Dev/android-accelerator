package com.androidaccelerator.p10.ch01

/** A tiny server with a list, newest first. */
class NewsServer(ids: IntRange) {
    private val ids = ids.sortedDescending().toMutableList()
    fun publish(id: Int) { ids += id; ids.sortDescending() }

    fun byOffset(offset: Int, limit: Int): List<Int> = ids.drop(offset).take(limit)

    fun byCursor(after: Int?, limit: Int): List<Int> =
        ids.filter { after == null || it < after }.take(limit) // 👈 "older than this one"
}
