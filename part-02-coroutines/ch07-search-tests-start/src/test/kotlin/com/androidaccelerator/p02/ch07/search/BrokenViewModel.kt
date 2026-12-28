@file:OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)

package com.androidaccelerator.p02.ch07.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidaccelerator.p02.ch07.search.SearchState.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.io.IOException

/** The same ViewModel, each time with one bug. Your tests have to notice every one of them. */
enum class Bug { NO_DEBOUNCE, WAITS_TOO_LONG, OLD_ANSWER_WINS, SEARCHES_TWICE, DIES_AFTER_AN_ERROR }

class BrokenViewModel(private val bug: Bug?, private val api: SearchApi, private val io: CoroutineDispatcher) : ViewModel(), SearchModel {
    private val typed = MutableSharedFlow<String>(replay = 1)

    override val state: StateFlow<SearchState> = typed
        .let { if (bug == Bug.NO_DEBOUNCE) it else it.debounce(if (bug == Bug.WAITS_TOO_LONG) 3_000 else 300) }
        .let { if (bug == Bug.SEARCHES_TWICE) it else it.distinctUntilChanged() }
        .let { if (bug == Bug.OLD_ANSWER_WINS) it.flatMapMerge(transform = ::results) else it.flatMapLatest(::results) }
        .catch { e -> if (e is IOException) emit(Failed) else throw e }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Idle)

    override fun onType(text: String) { typed.tryEmit(text) }

    private fun results(query: String): Flow<SearchState> = if (query.isEmpty()) flowOf(Idle) else flow {
        emit(Loading(query))
        emit(Results(withContext(io) { api.search(query) }))
    }.catch { e -> if (e is IOException && bug != Bug.DIES_AFTER_AN_ERROR) emit(Failed) else throw e }
}
