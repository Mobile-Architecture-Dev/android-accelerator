package com.androidaccelerator.p13.ch02.inspector

import kotlinx.coroutines.flow.StateFlow

data class Book(val id: Long, val title: String)

interface Books {
    /** Asks the server. Throws an IOException without a network. */
    suspend fun find(words: String): List<Book>
}

sealed interface SearchState {
    data object Start : SearchState
    data object Searching : SearchState
    data class Found(val books: List<Book>) : SearchState
    data object Nothing : SearchState
    data object NoNetwork : SearchState
}

interface SearchModel {
    val state: StateFlow<SearchState>
    fun search(words: String)
}
