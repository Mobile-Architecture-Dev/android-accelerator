package com.androidaccelerator.p02.ch07.s1_time

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Shows a message, and hides it after 3 seconds. */
class Banner(private val scope: CoroutineScope) {
    private val _text = MutableStateFlow<String?>(null)
    val text: StateFlow<String?> = _text.asStateFlow()

    fun show(message: String) = scope.launch {
        _text.value = message
        delay(3_000)
        _text.value = null
    }
}
