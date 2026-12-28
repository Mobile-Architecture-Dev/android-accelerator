package com.androidaccelerator.p02.ch05.checkout

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

/** In the app, that's a ViewModel, and `scope` is its `viewModelScope`. */
class CheckoutModel(totals: Flow<Int>, scope: CoroutineScope) {
    private val nextId = AtomicLong()
    private val messages = MutableStateFlow<List<Message>>(emptyList())

    val state: StateFlow<CheckoutState> =
        combine(totals.onStart<Int?> { emit(null) }, messages) { total, waiting ->
            CheckoutState(total, waiting.firstOrNull())
        }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), CheckoutState())

    fun showMessage(text: String) {
        val message = Message(nextId.incrementAndGet(), text)
        messages.update { it + message }
    }

    fun onMessageShown(id: Long) = messages.update { list -> list.filterNot { it.id == id } }
}
