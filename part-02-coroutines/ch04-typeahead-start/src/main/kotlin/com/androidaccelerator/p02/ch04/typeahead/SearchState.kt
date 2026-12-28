package com.androidaccelerator.p02.ch04.typeahead

sealed interface SearchState {
    data object Idle : SearchState                                // nothing to search for
    data class Loading(val query: String) : SearchState
    data class Results(val query: String, val items: List<String>) : SearchState
    data class Failed(val query: String) : SearchState
}

fun interface SearchApi {
    suspend fun search(query: String): List<String>
}
