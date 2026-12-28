@file:OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch04.typeahead

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.io.IOException

private const val MIN_LENGTH = 2

fun searchStates(typed: Flow<String>, api: SearchApi): Flow<SearchState> = typed
    .map { it.trim() }
    .debounce { if (it.length < MIN_LENGTH) 0L else 300L }
    .distinctUntilChanged()
    .flatMapLatest { query ->
        if (query.length < MIN_LENGTH) flowOf(SearchState.Idle) else api.states(query)
    }

/** One request. Its errors end here, so the stream above lives on. */
private fun SearchApi.states(query: String): Flow<SearchState> = flow {
    emit(SearchState.Loading(query))
    emit(SearchState.Results(query, search(query)))
}.catch { e ->
    if (e !is IOException) throw e
    emit(SearchState.Failed(query))
}
