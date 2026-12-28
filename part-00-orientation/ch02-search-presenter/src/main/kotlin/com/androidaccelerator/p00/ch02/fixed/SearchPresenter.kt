package com.androidaccelerator.p00.ch02.fixed

import com.androidaccelerator.p00.ch02.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

/** ✅ Waits for a pause in typing and cancels the older request. See chapter 0.2.2. */
class SearchPresenter(private val repository: ProductRepository, scope: CoroutineScope) {
    private val query = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val results: StateFlow<List<String>> = query
        .debounce(300)                                    // wait for a pause in typing
        .mapLatest { text ->                              // 👈 cancels the older request
            if (text.isBlank()) emptyList() else repository.search(text)
        }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onQueryChanged(text: String) { query.value = text }
}
