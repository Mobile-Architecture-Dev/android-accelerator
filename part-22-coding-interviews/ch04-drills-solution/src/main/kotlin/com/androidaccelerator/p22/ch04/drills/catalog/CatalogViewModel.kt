package com.androidaccelerator.p22.ch04.drills.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatalogViewModel(private val api: CatalogApi, private val saved: SavedStateHandle) : ViewModel() {
    private val _state = MutableStateFlow(CatalogState(saved["query"] ?: "", saved["onlyInStock"] ?: false))
    val state = _state.asStateFlow()

    private var job: Job? = null // 👈 one job for everything: a new search stops whatever is running
    private var nextPage = 0

    init { restart() }

    fun onQuery(query: String) {
        if (query == _state.value.query) return
        saved["query"] = query
        _state.update { it.copy(query = query) }
        restart(afterMillis = 300)
    }

    fun onOnlyInStock(on: Boolean) {
        saved["onlyInStock"] = on
        _state.update { it.copy(onlyInStock = on) }
        restart()
    }

    fun onEndReached() {
        val content = _state.value.results as? Results.Content ?: return
        if (content.hasMore && content.tail == Tail.IDLE && job?.isActive != true) append(content) // 👈 a new search comes first
    }

    fun onRetry() {
        val content = _state.value.results as? Results.Content
        if (content == null) restart() else if (content.tail == Tail.FAILED && job?.isActive != true) append(content)
    }

    private fun restart(afterMillis: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(afterMillis)
            show(Results.Loading)
            show(load(page = 0, before = emptyList(), ifItFails = Results.Failed))
        }
    }

    private fun append(content: Results.Content) {
        show(content.copy(tail = Tail.LOADING))
        job = viewModelScope.launch { show(load(nextPage, content.products, content.copy(tail = Tail.FAILED))) }
    }

    private suspend fun load(page: Int, before: List<Product>, ifItFails: Results): Results = try {
        val answer = api.search(_state.value.query.trim(), _state.value.onlyInStock, page)
        nextPage = page + 1
        val all = (before + answer.products).distinctBy { it.id } // 👈 pages shift, and then products come twice
        if (all.isEmpty()) Results.Empty else Results.Content(all, answer.hasMore)
    } catch (_: IOException) { // not Exception: that would also swallow the cancellation
        ifItFails
    }

    private fun show(results: Results) = _state.update { it.copy(results = results) }
}
