package com.androidaccelerator.p02.ch01.scopes

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Call it on the main thread. */
fun CoroutineScope.greet(log: MutableList<String>) {
    log += "A"
    launch(Dispatchers.Main) { log += "B: Main" }
    launch(Dispatchers.Main.immediate) { log += "C: Main.immediate" }
    log += "D"
}
