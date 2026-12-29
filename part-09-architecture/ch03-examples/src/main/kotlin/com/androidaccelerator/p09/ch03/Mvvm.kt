package com.androidaccelerator.p09.ch03

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ❌ Three fields, and most of their combinations are nonsense: loading, with an error, and with trains. */
data class LooseUiState(val loading: Boolean = false, val trains: List<Train> = emptyList(), val error: String? = null)

/** ✅ Exactly one of these is true. */
sealed interface TrainsUiState {
    data object Start : TrainsUiState
    data object Loading : TrainsUiState
    data class Empty(val station: String) : TrainsUiState
    data class Content(val trains: List<Train>) : TrainsUiState
    data class Error(val message: String) : TrainsUiState
}

/** MVVM: the ViewModel describes, and whoever is there looks at it. */
class TrainsViewModel(private val server: TrainServer) : ViewModel() {
    private val _state = MutableStateFlow<TrainsUiState>(TrainsUiState.Start)
    val state: StateFlow<TrainsUiState> = _state.asStateFlow()
    private var search: Job? = null

    fun onSearch(station: String) {
        search?.cancel() // 👈 otherwise, the slow answer for "Ber" may come after the one for "Berlin"
        search = viewModelScope.launch {
            _state.value = TrainsUiState.Loading
            _state.value = try {
                val trains = server.next(station)
                if (trains.isEmpty()) TrainsUiState.Empty(station) else TrainsUiState.Content(trains)
            } catch (e: IOException) { TrainsUiState.Error("No connection") }
        }
    }
}
