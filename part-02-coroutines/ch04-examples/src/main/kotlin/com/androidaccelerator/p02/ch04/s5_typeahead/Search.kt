package com.androidaccelerator.p02.ch04.s5_typeahead

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
fun results(typed: Flow<String>, search: suspend (String) -> List<String>): Flow<List<String>> =
    typed
        .map { it.trim() }
        .debounce(300)                       // wait for a pause in the typing
        .distinctUntilChanged()              // the same text again? Nothing to do
        .flatMapLatest { query ->            // a new text cancels the old request
            flow { emit(if (query.isEmpty()) emptyList() else search(query)) }
        }
