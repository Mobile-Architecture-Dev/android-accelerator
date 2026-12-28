package com.androidaccelerator.p02.ch05.checkout

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** In the app, that's a ViewModel, and `scope` is its `viewModelScope`. */
class CheckoutModel(totals: Flow<Int>, scope: CoroutineScope) {
    private val _state = MutableStateFlow(CheckoutState())
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    init {
        scope.launch {
            totals.collect { total -> _state.update { it.copy(totalCents = total) } }
        }
    }

    fun showMessage(text: String) = _state.update { it.copy(message = Message(0, text)) }

    fun onMessageShown(id: Long) = Unit      // TODO: and now?
}
