package com.androidaccelerator.p00.ch02.buggy

import com.androidaccelerator.p00.ch02.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ❌ Every keystroke starts its own request, and the slowest answer wins. See chapter 0.2.2. */
class SearchPresenter(
    private val repository: ProductRepository,
    private val scope: CoroutineScope,
) {
    private val _results = MutableStateFlow<List<String>>(emptyList())
    val results: StateFlow<List<String>> = _results.asStateFlow()

    fun onQueryChanged(query: String) {
        scope.launch {
            _results.value = repository.search(query)
        }
    }
}
