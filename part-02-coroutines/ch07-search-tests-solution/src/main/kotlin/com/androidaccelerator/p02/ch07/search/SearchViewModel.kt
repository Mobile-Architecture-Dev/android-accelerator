@file:OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidaccelerator.p02.ch07.search.SearchState.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.io.IOException

class SearchViewModel(
    private val api: SearchApi,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), SearchModel {
    private val typed = MutableStateFlow("")

    override val state: StateFlow<SearchState> = typed
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query -> if (query.isEmpty()) flowOf(Idle) else results(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Idle)

    override fun onType(text: String) { typed.value = text }

    private fun results(query: String): Flow<SearchState> = flow {
        emit(Loading(query))
        emit(Results(withContext(io) { api.search(query) }))
    }.catch { e -> if (e is IOException) emit(Failed) else throw e }
}
