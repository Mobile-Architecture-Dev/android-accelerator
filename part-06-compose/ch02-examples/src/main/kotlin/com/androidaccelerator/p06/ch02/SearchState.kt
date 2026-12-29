package com.androidaccelerator.p06.ch02

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** A plain class that holds the state and the rules of one UI element. */
@Stable
class SearchState(query: String = "", open: Boolean = false) {
    var query by mutableStateOf(query)
        private set
    var open by mutableStateOf(open)
        private set
    val canSearch get() = query.trim().length >= 2         // calculated, not stored

    fun type(text: String) { query = text; open = true }
    fun close() { query = ""; open = false }

    companion object {
        val Saver: Saver<SearchState, Any> = listSaver(
            save = { listOf(it.query, it.open) },
            restore = { SearchState(it[0] as String, it[1] as Boolean) },
        )
    }
}

@Composable
fun rememberSearchState(): SearchState = rememberSaveable(saver = SearchState.Saver) { SearchState() }
