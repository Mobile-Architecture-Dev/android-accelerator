package com.androidaccelerator.p13.ch02.inspector

import java.io.IOException
import kotlinx.coroutines.delay

/** A library with a few books. It can be slow, and it can lose its network. */
class FakeBooks(vararg titles: String) : Books {
    private val all = titles.mapIndexed { index, title -> Book(index + 1L, title) }
    private val slow = mutableMapOf<String, Long>()
    var offline = false

    fun answerSlowly(words: String, ms: Long) { slow[words] = ms }

    override suspend fun find(words: String): List<Book> {
        delay(slow[words] ?: 100)
        if (offline) throw IOException("No network")
        return all.filter { words in it.title }
    }
}
