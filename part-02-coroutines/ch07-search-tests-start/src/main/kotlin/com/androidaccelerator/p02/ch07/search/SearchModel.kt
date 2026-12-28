package com.androidaccelerator.p02.ch07.search

import kotlinx.coroutines.flow.StateFlow

sealed interface SearchState {
    data object Idle : SearchState
    data class Loading(val query: String) : SearchState
    data class Results(val items: List<String>) : SearchState
    data object Failed : SearchState
}

fun interface SearchApi {
    suspend fun search(query: String): List<String>
}

interface SearchModel {
    val state: StateFlow<SearchState>
    fun onType(text: String)
}
