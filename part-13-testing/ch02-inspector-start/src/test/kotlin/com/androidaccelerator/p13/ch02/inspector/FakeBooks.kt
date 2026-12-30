package com.androidaccelerator.p13.ch02.inspector

/** A library with a few books. */
class FakeBooks(vararg titles: String) : Books {
    // TODO: really search in the titles. And how does a test make it slow, or offline?
    override suspend fun find(words: String): List<Book> = emptyList()
}
