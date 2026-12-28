package com.androidaccelerator.p02.ch01.scopes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProfileViewModel(private val loadName: suspend () -> String) : ViewModel() {
    var title = "Loading…"
        private set

    fun load(): Job = viewModelScope.launch {     // starts on the main thread
        title = loadName()                        // suspends, and comes back to the main thread
    }
}

suspend fun slowName(): String {
    delay(1_000)
    return "Mina"
}
