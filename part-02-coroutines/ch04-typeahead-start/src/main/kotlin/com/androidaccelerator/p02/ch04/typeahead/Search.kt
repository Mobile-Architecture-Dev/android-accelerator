package com.androidaccelerator.p02.ch04.typeahead

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException

/** One request for each letter, one after the other. And the first error is the last one. */
fun searchStates(typed: Flow<String>, api: SearchApi): Flow<SearchState> = flow {
    try {
        typed.collect { query ->
            emit(SearchState.Loading(query))
            emit(SearchState.Results(query, api.search(query)))
        }
    } catch (e: IOException) {
        emit(SearchState.Failed(""))
    }
}
