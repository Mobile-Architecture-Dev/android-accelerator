package com.androidaccelerator.p22.ch06.gauntlet.pr01

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * PR 1: "Search while typing. Tested on my phone, works great."
 */
class SearchViewModel(private val search: suspend (String) -> List<String>) : ViewModel() {
    private val _hits = MutableStateFlow(emptyList<String>())
    val hits = _hits.asStateFlow()

    fun onQuery(text: String) {
        viewModelScope.launch { _hits.value = search(text) }
    }
}
