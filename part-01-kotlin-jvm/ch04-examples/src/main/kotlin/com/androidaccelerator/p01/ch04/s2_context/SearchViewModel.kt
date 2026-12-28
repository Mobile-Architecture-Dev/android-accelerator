package com.androidaccelerator.p01.ch04.s2_context

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OldSearchViewModel {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun onTyped(text: String) { _query.value = text }
}

class SearchViewModel {
    val query: StateFlow<String>
        field = MutableStateFlow("")

    fun onTyped(text: String) { query.value = text }
}
