package com.androidaccelerator.p20.ch02.traps

/** The latest search first. A search that's repeated moves to the top. */
interface RecentSearches {
    fun add(query: String)
    fun all(): List<String>
}

/** Creates a fresh one that remembers at most [limit] searches. */
typealias Maker = (limit: Int) -> RecentSearches
