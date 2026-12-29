package com.androidaccelerator.p09.ch03

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchState(val station: String = "", val loading: Boolean = false, val trains: List<Train> = emptyList(), val error: String? = null)

/** MVI: everything that can happen, in one list. What the user does, and what comes back. */
sealed interface SearchIntent {
    data class Search(val station: String) : SearchIntent
    data class Arrived(val station: String, val trains: List<Train>) : SearchIntent
    data class Failed(val station: String) : SearchIntent
}

/** Old state plus intent gives the new state. No clock, no network, no coroutine. */
fun reduce(state: SearchState, intent: SearchIntent): SearchState = when (intent) {
    is SearchIntent.Search -> SearchState(station = intent.station, loading = true)
    is SearchIntent.Arrived -> if (intent.station != state.station) state else state.copy(loading = false, trains = intent.trains)
    is SearchIntent.Failed -> if (intent.station != state.station) state else state.copy(loading = false, error = "No connection")
}

class SearchViewModel(private val server: TrainServer) : ViewModel() {
    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()
    private var search: Job? = null

    fun send(intent: SearchIntent) {
        _state.update { reduce(it, intent) } // 👈 the only line that changes the state
        if (intent is SearchIntent.Search) load(intent.station)
    }

    private fun load(station: String) {
        search?.cancel()
        search = viewModelScope.launch {
            send(try { SearchIntent.Arrived(station, server.next(station)) } catch (e: IOException) { SearchIntent.Failed(station) })
        }
    }
}
