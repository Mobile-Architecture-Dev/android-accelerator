package com.androidaccelerator.p13.ch02.inspector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(private val books: Books) : ViewModel(), SearchModel {
    private val _state = MutableStateFlow<SearchState>(SearchState.Start)
    override val state = _state.asStateFlow()
    private var running: Job? = null

    override fun search(words: String) {
        running?.cancel() // 👈 the old question doesn't matter any more
        running = viewModelScope.launch {
            _state.value = SearchState.Searching
            _state.value = try {
                val found = books.find(words.trim())
                if (found.isEmpty()) SearchState.Nothing else SearchState.Found(found)
            } catch (e: IOException) {
                SearchState.NoNetwork
            }
        }
    }
}
